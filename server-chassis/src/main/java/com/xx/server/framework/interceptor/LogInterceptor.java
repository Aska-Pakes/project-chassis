package com.xx.server.framework.interceptor;

import com.xx.server.common.util.ServletUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * 请求日志拦截器
 * <p>
 * 在每个 HTTP 请求的前后记录日志:
 * - 请求前: method, URI, 客户端IP
 * - 请求后: 响应状态码, 处理耗时(ms)
 * <p>
 * 日志格式示例:
 * <pre>
 * [API] POST /auth/login from 192.168.1.100
 * [API] POST /auth/login → 200 (45ms)
 * [API] GET /system/user/page from 192.168.1.101
 * [API] GET /system/user/page → 200 (23ms)
 * </pre>
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Slf4j
@Component
public class LogInterceptor implements HandlerInterceptor {

    /** 请求开始时间戳的属性名 (存储在 request attribute 中) */
    private static final String START_TIME_KEY = "requestStartTime";

    /**
     * 请求处理前 — 记录请求摘要
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     * @param handler  处理器
     * @return true=继续执行, false=中断请求
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 记录开始时间 (用于计算处理耗时)
        request.setAttribute(START_TIME_KEY, System.currentTimeMillis());

        String method = request.getMethod();
        String uri = request.getRequestURI();
        String ip = ServletUtils.getClientIp(request);

        // 打印请求日志
        log.info("[API] {} {} from {}", method, uri, ip);

        return true;
    }

    /**
     * 请求处理后 (视图渲染前) — 记录响应状态和耗时
     *
     * @param request      HTTP 请求
     * @param response     HTTP 响应
     * @param handler      处理器
     * @param modelAndView 模型和视图 (JSON 接口为 null)
     */
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView modelAndView) {
        Long startTime = (Long) request.getAttribute(START_TIME_KEY);
        if (startTime != null) {
            long elapsed = System.currentTimeMillis() - startTime;
            String method = request.getMethod();
            String uri = request.getRequestURI();
            int status = response.getStatus();

            log.info("[API] {} {} → {} ({}ms)", method, uri, status, elapsed);

            // 慢请求告警 (超过 3 秒)
            if (elapsed > 3000) {
                log.warn("[SLOW] {} {} took {}ms (>3000ms)", method, uri, elapsed);
            }
        }
    }

    /**
     * 请求完成后 (视图渲染后) — 异常处理
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        if (ex != null) {
            log.error("[API] {} {} 异常: {}", request.getMethod(),
                    request.getRequestURI(), ex.getMessage());
        }
    }
}
