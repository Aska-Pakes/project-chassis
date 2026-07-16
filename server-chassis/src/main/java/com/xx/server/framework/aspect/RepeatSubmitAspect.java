package com.xx.server.framework.aspect;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;
import com.xx.server.common.annotation.RepeatSubmit;
import com.xx.server.common.constant.Constants;
import com.xx.server.common.enums.ResultCode;
import com.xx.server.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * 防重复提交切面
 * <p>
 * 拦截标注了 @RepeatSubmit 注解的方法，确保在指定时间窗口内同一用户不能提交相同参数的请求。
 * <p>
 * 实现:
 * 1. 构建 Redis Key = "repeat_submit:{userId}:{方法签名}:{参数MD5}"
 * 2. 使用 SETNX 命令尝试设置一个带 TTL 的标记
 * 3. 如果 SETNX 成功 → 执行方法 (方法执行完后删除标记)
 * 4. 如果 SETNX 失败 → 返回"请勿重复提交"
 * <p>
 * 安全性:
 * - userId 从 Sa-Token 获取 (未登录则不防重复)
 * - MD5(params) 确保只有完全相同参数的请求才被拦截
 * - TTL 到期自动释放 (防止死锁)
 * - finally 块中主动删除 (执行完毕立即释放)
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Slf4j
@Aspect
@Component
public class RepeatSubmitAspect {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 环绕通知
     */
    @Around("@annotation(repeatSubmit)")
    public Object around(ProceedingJoinPoint point, RepeatSubmit repeatSubmit) throws Throwable {
        // 未登录用户不进行防重复校验 (无法区分用户)
        if (!StpUtil.isLogin()) {
            log.debug("用户未登录，跳过防重复提交校验");
            return point.proceed();
        }

        String key = buildKey(point, repeatSubmit);
        long interval = repeatSubmit.timeUnit().toMillis(repeatSubmit.interval());

        // SETNX: 尝试设置标记 (只在 key 不存在时成功)
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(key, "1", interval, TimeUnit.MILLISECONDS);

        if (Boolean.FALSE.equals(success)) {
            log.warn("重复提交被拦截: key={}", key);
            throw new BusinessException(
                    ResultCode.DUPLICATE_SUBMIT,
                    repeatSubmit.message()
            );
        }

        log.debug("防重复提交通行: key={}, interval={}ms", key, interval);
        try {
            return point.proceed();
        } finally {
            // 方法执行完后主动删除标记 (不等 TTL 自动过期)
            // 这样用户在间隔时间之后可以再次提交
            redisTemplate.delete(key);
        }
    }

    /**
     * 构建防重复提交的 Redis Key
     * <p>
     * 格式: repeat_submit:{userId}:{类名}#{方法名}:{参数MD5}
     *
     * @param point        切点
     * @param repeatSubmit 注解实例
     * @return Redis Key
     */
    private String buildKey(ProceedingJoinPoint point, RepeatSubmit repeatSubmit) {
        String userId = StpUtil.getLoginIdAsString();
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        // 方法签名: 类名#方法名
        String methodSig = point.getTarget().getClass().getSimpleName() + "#" + method.getName();

        // 参数 MD5 (用于区分不同的参数组合)
        String argsMd5 = DigestUtil.md5Hex(JSONUtil.toJsonStr(point.getArgs()));

        return Constants.REPEAT_SUBMIT_KEY + ":" + userId + ":" + methodSig + ":" + argsMd5;
    }
}
