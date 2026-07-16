package com.xx.server.common.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁注解
 * <p>
 * 基于 Redisson RLock 实现的分布式锁。
 * 标注在方法上，确保同一时刻只有一个节点/线程能执行该方法。
 * <p>
 * 使用示例:
 * <pre>{@code
 * @DistributedLock(key = "'order:pay:' + #orderId", waitTime = 5, leaseTime = 10)
 * public void processPayment(Long orderId) { ... }
 * // 对同一 orderId 的支付操作串行化
 * }</pre>
 * <p>
 * 可靠机制:
 * - Redisson Watchdog: 如果未指定 leaseTime，看门狗会自动续期 (默认30秒续一次)
 * - try-finally: 切面保证在方法返回/异常时自动释放锁
 * - waitTime: 获取锁的最大等待时间，超时抛出异常
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DistributedLock {

    /** 锁的 key (支持 SpEL 表达式，如 "'order:' + #orderId") */
    String key();

    /** 获取锁的最大等待时间 (0=非阻塞，获取不到立即失败) */
    long waitTime() default 3;

    /** 锁的持有时间 (超时自动释放，-1=由 Redisson Watchdog 自动续期) */
    long leaseTime() default -1;

    /** 时间单位 */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /** 获取锁失败时的提示消息 */
    String message() default "操作正在进行中，请稍后重试";
}
