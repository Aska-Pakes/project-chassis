package com.xx.server.common.annotation;

import java.lang.annotation.*;

/**
 * 操作日志记录注解
 * <p>
 * 标注在 Controller 方法上，自动记录操作日志（方法名、参数、返回值、耗时）。
 * <p>
 * 使用示例:
 * <pre>{@code
 * @Log(value = "用户登录", saveParams = true, saveResult = false)
 * @PostMapping("/login")
 * public R<LoginVO> login(@RequestBody LoginDTO dto) { ... }
 * }</pre>
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    /** 操作描述 (如 "用户登录", "新增用户") */
    String value() default "";

    /** 是否记录请求参数 (默认 true，但密码等敏感字段建议设为 false) */
    boolean saveParams() default true;

    /** 是否记录响应结果 (默认 false，避免大对象撑满日志) */
    boolean saveResult() default false;
}
