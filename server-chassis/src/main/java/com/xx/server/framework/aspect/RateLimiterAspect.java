package com.xx.server.framework.aspect;

import cn.hutool.core.util.StrUtil;
import com.xx.server.common.annotation.RateLimiter;
import com.xx.server.common.constant.Constants;
import com.xx.server.common.enums.ResultCode;
import com.xx.server.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 接口限流切面
 * <p>
 * 拦截标注了 @RateLimiter 注解的方法，使用 Redisson 的分布式令牌桶实现限流。
 * <p>
 * 原理:
 * - 每个 @RateLimiter 注解对应一个 Redisson RRateLimiter
 * - RateType.OVERALL 表示所有实例共享限流 (不是单机限流)
 * - 在方法执行前 tryAcquire 获取令牌，超时未获取则抛出异常
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Slf4j
@Aspect
@Component
public class RateLimiterAspect {

    @Autowired
    private RedissonClient redissonClient;

    /**
     * 环绕通知
     */
    @Around("@annotation(rateLimiter)")
    public Object around(ProceedingJoinPoint point, RateLimiter rateLimiter) throws Throwable {
        // 构建限流 key
        String key = buildKey(point, rateLimiter);
        RateIntervalUnit intervalUnit = convertUnit(rateLimiter.rateIntervalUnit());

        // 获取或创建 RRateLimiter
        // RateType.OVERALL = 所有 Redisson 实例共享限流 (分布式)
        RRateLimiter rRateLimiter = redissonClient.getRateLimiter(key);
        // trySetRate: 只在 key 不存在时设置 (幂等)
        // Redisson API: trySetRate(RateType, long rate, long rateInterval, RateIntervalUnit)
        rRateLimiter.trySetRate(RateType.OVERALL, (long) rateLimiter.rate(), rateLimiter.rateInterval(), intervalUnit);

        // 尝试获取许可
        boolean acquired = rRateLimiter.tryAcquire(rateLimiter.timeout(), rateLimiter.timeUnit());

        if (!acquired) {
            log.warn("限流触发: key={}, 方法={}", key, point.getSignature().toShortString());
            throw new BusinessException(
                    ResultCode.RATE_LIMIT_EXCEEDED,
                    rateLimiter.message()
            );
        }

        log.debug("限流通行: key={}, 方法={}", key, point.getSignature().toShortString());
        return point.proceed();
    }

    /**
     * 构建限流的 Redis Key
     * <p>
     * 格式: rate_limit:类名:方法名:注解key
     */
    private String buildKey(ProceedingJoinPoint point, RateLimiter rateLimiter) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        String className = point.getTarget().getClass().getSimpleName();
        String methodName = method.getName();

        StringBuilder sb = new StringBuilder(Constants.RATE_LIMIT_KEY);
        sb.append(":").append(className)
          .append(":").append(methodName);

        if (StrUtil.isNotBlank(rateLimiter.key())) {
            sb.append(":").append(rateLimiter.key());
        }

        return sb.toString();
    }

    /**
     * 把 java.util.concurrent.TimeUnit 转换为 Redisson 的 RateIntervalUnit
     */
    private RateIntervalUnit convertUnit(java.util.concurrent.TimeUnit unit) {
        return switch (unit) {
            case MILLISECONDS -> RateIntervalUnit.MILLISECONDS;
            case SECONDS -> RateIntervalUnit.SECONDS;
            case MINUTES -> RateIntervalUnit.MINUTES;
            case HOURS -> RateIntervalUnit.HOURS;
            case DAYS -> RateIntervalUnit.DAYS;
            default -> RateIntervalUnit.SECONDS;
        };
    }
}
