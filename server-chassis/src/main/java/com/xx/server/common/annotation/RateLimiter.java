package com.xx.server.common.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 接口限流注解
 * <p>
 * 基于 Redisson RRateLimiter (令牌桶算法) 实现的分布式限流。
 * 标注在 Controller 方法上，限制该方法在指定时间窗口内的最大调用次数。
 * <p>
 * 使用示例:
 * <pre>{@code
 * @RateLimiter(key = "login", rate = 5, rateInterval = 1)
 * @PostMapping("/login")
 * public R<LoginVO> login(@RequestBody LoginDTO dto) { ... }
 * // 限制: key="login" 的方法每秒最多 5 次请求
 * }</pre>
 * <p>
 * 限流器以 Redisson 分布式方式工作，多实例部署时针对同一 key 的限流是全局准确的。
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimiter {

    /** 限流 key (会与 prefix 拼接为 Redis key) */
    String key() default "";

    /** 每个时间窗口内的许可数 (即 QPS) */
    double rate() default 10;

    /** 时间窗口大小 (配合 rateIntervalUnit 使用) */
    long rateInterval() default 1;

    /** 时间窗口单位 */
    TimeUnit rateIntervalUnit() default TimeUnit.SECONDS;

    /** 获取许可的最大等待时间 (0=非阻塞，获取不到立即失败) */
    long timeout() default 3;

    /** 等待时间的单位 */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /** 限流失败时的提示消息 */
    String message() default "请求过于频繁，请稍后再试";
}
