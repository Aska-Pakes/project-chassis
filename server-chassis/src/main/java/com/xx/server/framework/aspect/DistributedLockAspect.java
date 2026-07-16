package com.xx.server.framework.aspect;

import com.xx.server.common.annotation.DistributedLock;
import com.xx.server.common.constant.Constants;
import com.xx.server.common.exception.SystemException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 分布式锁切面
 * <p>
 * 拦截标注了 @DistributedLock 注解的方法，使用 Redisson RLock 实现分布式互斥。
 * <p>
 * 特性:
 * - 支持 SpEL 表达式动态生成锁 key (如 "'order:pay:' + #orderId")
 * - 支持 waitTime: 获取锁的最大等待时间
 * - 支持 leaseTime: 锁的自动释放时间 (-1=Watchdog 自动续期)
 * - try-finally 保证锁一定被释放
 * <p>
 * Watchdog 机制:
 * 如果 leaseTime = -1，Redisson 的看门狗会每 30 秒自动续期锁的过期时间，
 * 直到锁被显式释放。这防止了业务执行时间超过锁过期时间导致的锁提前释放问题。
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Slf4j
@Aspect
@Component
public class DistributedLockAspect {

    @Autowired
    private RedissonClient redissonClient;

    /** 参数名解析器 (用于获取方法参数名) */
    private final ParameterNameDiscoverer nameDiscoverer = new DefaultParameterNameDiscoverer();

    /** SpEL 表达式解析器 */
    private final ExpressionParser parser = new SpelExpressionParser();

    /**
     * 环绕通知
     */
    @Around("@annotation(distributedLock)")
    public Object around(ProceedingJoinPoint point, DistributedLock distributedLock) throws Throwable {
        // 解析 SpEL 表达式获取动态 key
        String key = parseKey(distributedLock.key(), point);

        // 构建完整的 Redis Key
        String lockKey = Constants.DISTRIBUTED_LOCK_KEY + ":" + key;

        // 获取 Redisson 分布式锁
        RLock lock = redissonClient.getLock(lockKey);

        boolean locked = false;
        try {
            // 尝试获取锁
            if (distributedLock.leaseTime() > 0) {
                // 指定了 leaseTime: 锁在 leaseTime 后自动释放
                locked = lock.tryLock(distributedLock.waitTime(), distributedLock.leaseTime(),
                        distributedLock.timeUnit());
            } else {
                // leaseTime = -1: 使用 Watchdog 自动续期机制
                locked = lock.tryLock(distributedLock.waitTime(), distributedLock.timeUnit());
            }

            if (!locked) {
                log.warn("获取分布式锁失败: key={}, 方法={}",
                        lockKey, point.getSignature().toShortString());
                throw new SystemException(distributedLock.message());
            }

            log.debug("获取分布式锁成功: key={}, 方法={}",
                    lockKey, point.getSignature().toShortString());

            // 执行业务方法
            return point.proceed();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取分布式锁被中断: key={}", lockKey, e);
            throw new SystemException(distributedLock.message(), e);

        } finally {
            // 只有成功获取了锁才需要释放
            if (locked && lock.isHeldByCurrentThread()) {
                try {
                    lock.unlock();
                    log.debug("释放分布式锁: key={}", lockKey);
                } catch (Exception e) {
                    log.error("释放分布式锁异常: key={}", lockKey, e);
                }
            }
        }
    }

    /**
     * 解析 SpEL 表达式
     * <p>
     * 将注解中的 SpEL 表达式（如 "'order:' + #orderId"）解析为实际字符串。
     * <p>
     * 支持的表达式示例:
     * - "#userId" → 解析为方法的 userId 参数值
     * - "'user:' + #user.id" → 解析为 user 对象的 id 属性
     * - "'order:pay:' + #orderId" → 拼接字符串
     *
     * @param expression SpEL 表达式
     * @param point      切点
     * @return 解析后的字符串
     */
    private String parseKey(String expression, ProceedingJoinPoint point) {
        // 如果 key 中不包含 SpEL 标记符 # 或 '，直接返回原值
        if (!expression.contains("#") && !expression.contains("'")) {
            return expression;
        }

        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        Object[] args = point.getArgs();

        // 创建 SpEL 评估上下文
        EvaluationContext context = new StandardEvaluationContext();
        // 绑定方法参数名 → 参数值
        String[] paramNames = nameDiscoverer.getParameterNames(method);
        if (paramNames != null) {
            for (int i = 0; i < paramNames.length && i < args.length; i++) {
                context.setVariable(paramNames[i], args[i]);
            }
        }

        // 解析 SpEL 表达式
        try {
            return parser.parseExpression(expression).getValue(context, String.class);
        } catch (Exception e) {
            log.error("SpEL表达式解析失败: expression={}, method={}", expression, method.getName(), e);
            // 降级: 返回原始表达式作为 key (避免因解析失败导致业务中断)
            return expression;
        }
    }
}
