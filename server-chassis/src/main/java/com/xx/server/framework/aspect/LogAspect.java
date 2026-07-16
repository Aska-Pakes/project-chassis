package com.xx.server.framework.aspect;

import cn.hutool.core.date.StopWatch;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.xx.server.common.annotation.Log;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 操作日志切面
 * <p>
 * 拦截标注了 @Log 注解的方法，自动记录:
 * - 方法执行前: 类名、方法名、操作描述、输入参数
 * - 方法执行后: 执行耗时、返回结果 (可选)
 * - 方法异常时: 异常信息
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Slf4j
@Aspect
@Component
public class LogAspect {

    private static final String PREFIX = "[OPERATION]";

    /**
     * 环绕通知
     * <p>
     * @annotation(logAnno) 将注解实例绑定到 logAnno 参数
     */
    @Around("@annotation(logAnno)")
    public Object around(ProceedingJoinPoint point, Log logAnno) throws Throwable {
        StopWatch sw = new StopWatch();
        sw.start();

        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        // 操作描述: 优先用注解值，否则用 "类名.方法名"
        String description = StrUtil.isNotBlank(logAnno.value())
                ? logAnno.value()
                : point.getTarget().getClass().getSimpleName() + "." + method.getName();

        // 请求参数日志 (脱敏处理)
        if (logAnno.saveParams()) {
            Object[] args = point.getArgs();
            String argsStr = (args != null && args.length > 0)
                    ? JSONUtil.toJsonStr(args[0])
                    : "无参数";
            log.info("{} 【{}】开始执行，参数: {}", PREFIX, description, truncate(argsStr, 500));
        } else {
            log.info("{} 【{}】开始执行", PREFIX, description);
        }

        try {
            // 执行目标方法
            Object result = point.proceed();
            sw.stop();
            long elapsed = sw.getLastTaskTimeMillis();

            // 响应结果日志
            if (logAnno.saveResult()) {
                String resultStr = result != null ? JSONUtil.toJsonStr(result) : "void";
                log.info("{} 【{}】执行成功，耗时: {}ms，结果: {}",
                        PREFIX, description, elapsed, truncate(resultStr, 200));
            } else {
                log.info("{} 【{}】执行成功，耗时: {}ms", PREFIX, description, elapsed);
            }

            // 慢方法告警
            if (elapsed > 3000) {
                log.warn("{} 【{}】执行缓慢！耗时: {}ms (>3000ms)", PREFIX, description, elapsed);
            }

            return result;

        } catch (Throwable e) {
            sw.stop();
            log.error("{} 【{}】执行异常，耗时: {}ms，异常: {}",
                    PREFIX, description, sw.getLastTaskTimeMillis(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 截断字符串，防止日志过长
     *
     * @param str    原始字符串
     * @param maxLen 最大长度
     * @return 截断后的字符串
     */
    private String truncate(String str, int maxLen) {
        if (str == null) {
            return "null";
        }
        if (str.length() <= maxLen) {
            return str;
        }
        return str.substring(0, maxLen) + "...(截断)";
    }
}
