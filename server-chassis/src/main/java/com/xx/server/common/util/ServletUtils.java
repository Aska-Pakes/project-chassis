package com.xx.server.common.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Servlet 工具类
 * <p>
 * 提供 HttpServletRequest/HttpServletResponse 相关的便捷方法:
 * - 获取当前请求/响应
 * - 获取客户端真实 IP (支持多级代理)
 * - 获取 Token
 * - 渲染 JSON 响应 (用于 Filter 层异常返回)
 *
 * @author Pakes
 * @date 2026/07/14
 */
public class ServletUtils {

    private ServletUtils() {
        // 工具类，禁止实例化
    }

    /**
     * 获取当前线程的 HttpServletRequest
     * <p>使用 Spring 的 RequestContextHolder，基于 ThreadLocal，只能在 Web 请求线程中调用。
     */
    public static HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    /**
     * 获取当前线程的 HttpServletResponse
     */
    public static HttpServletResponse getResponse() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getResponse() : null;
    }

    /**
     * 获取客户端真实 IP 地址
     * <p>
     * 依次从以下 Header 中获取 (按代理层级从近到远):
     * <ol>
     *   <li>X-Forwarded-For (标准代理头)</li>
     *   <li>X-Real-IP (Nginx 代理头)</li>
     *   <li>Proxy-Client-IP (Apache 代理头)</li>
     *   <li>WL-Proxy-Client-IP (WebLogic 代理头)</li>
     *   <li>HTTP_CLIENT_IP</li>
     *   <li>HTTP_X_FORWARDED_FOR</li>
     * </ol>
     * 如果以上都没有，则返回 remoteAddr。
     *
     * @param request HTTP 请求
     * @return 客户端 IP 地址
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) return "unknown";

        String[] headers = {
                "X-Forwarded-For",
                "X-Real-IP",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR"
        };

        for (String header : headers) {
            String ip = request.getHeader(header);
            if (StrUtil.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
                // X-Forwarded-For 可能包含多个 IP (逗号分隔)，取第一个
                int index = ip.indexOf(',');
                if (index > 0) {
                    ip = ip.substring(0, index).trim();
                }
                return ip;
            }
        }

        // 兜底: 直连 IP
        String remoteAddr = request.getRemoteAddr();
        return StrUtil.isNotBlank(remoteAddr) ? remoteAddr : "unknown";
    }

    /**
     * 从 Authorization Header 中提取 Bearer Token
     *
     * @param request HTTP 请求
     * @return Token 字符串 (不含 "Bearer " 前缀)，不存在返回 null
     */
    public static String getToken(HttpServletRequest request) {
        if (request == null) return null;
        String authHeader = request.getHeader("Authorization");
        if (StrUtil.isNotBlank(authHeader) && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    /**
     * 判断是否为 AJAX 请求
     */
    public static boolean isAjax(HttpServletRequest request) {
        return "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"));
    }

    /**
     * 将 JSON 渲染到响应 (用于 Filter 层不可用 @RestControllerAdvice 时)
     *
     * @param response HTTP 响应
     * @param object   要返回的对象 (会被序列化为 JSON)
     */
    public static void renderJson(HttpServletResponse response, Object object) {
        if (response == null) return;
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try (PrintWriter writer = response.getWriter()) {
            writer.write(JSONUtil.toJsonStr(object));
            writer.flush();
        } catch (IOException e) {
            // 无法写入响应，忽略
        }
    }
}
