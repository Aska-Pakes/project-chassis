package com.xx.server.common.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 防重复提交注解
 * <p>
 * 基于 Redis SETNX 实现的防重复提交。
 * 标注在 Controller 方法上，在指定时间间隔内同一用户对同一接口的相同参数请求只允许执行一次。
 * <p>
 * 实现原理: Redis Key = "repeat_submit:userId:方法签名:MD5(参数JSON)"
 * 第一次请求：SETNX 成功 → 执行方法
 * 第二次请求（间隔内）：SETNX 失败 → 返回"请勿重复提交"
 * <p>
 * 使用示例:
 * <pre>{@code
 * @RepeatSubmit(interval = 5000)
 * @PostMapping("/order")
 * public R<Long> createOrder(@RequestBody OrderDTO dto) { ... }
 * // 5秒内同一用户不能提交相同的订单
 * }</pre>
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RepeatSubmit {

    /** 防重复提交的时间窗口 (毫秒) */
    long interval() default 5000;

    /** 时间单位 */
    TimeUnit timeUnit() default TimeUnit.MILLISECONDS;

    /** 提交冲突时的提示消息 */
    String message() default "请勿重复提交";
}
