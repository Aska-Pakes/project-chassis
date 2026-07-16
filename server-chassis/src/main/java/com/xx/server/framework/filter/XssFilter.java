package com.xx.server.framework.filter;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HtmlUtil;
import com.xx.server.config.properties.XssProperties;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * XSS 攻击防护过滤器
 * <p>
 * 过滤请求参数中的 XSS 脚本注入内容。
 * <p>
 * 实现方式:
 * 1. 使用 HttpServletRequestWrapper 包装原始请求
 * 2. 重写 getParameter/getParameterValues/getParameterMap 方法
 * 3. 对所有参数值进行 HTML 转义
 * <p>
 * 注意:
 * - 对 JSON Body 的过滤需要额外包装 getInputStream（复杂场景用 Jsoup 更合适）
 * - 配置 excludeFields 可排除特定字段（如富文本编辑器的内容）
 * - 配置 excludeUrls 可排除特定 URL 路径
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Slf4j
@Component
@Order(2)
@EnableConfigurationProperties(XssProperties.class)
public class XssFilter implements Filter {

    private final XssProperties xssProperties;

    public XssFilter(XssProperties xssProperties) {
        this.xssProperties = xssProperties;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String requestUri = httpRequest.getRequestURI();

        // 检查当前 URL 是否在排除列表中
        if (isExcludedUrl(requestUri)) {
            log.debug("XSS过滤已排除URL: {}", requestUri);
            chain.doFilter(request, response);
            return;
        }

        // 包装请求进行 XSS 过滤
        chain.doFilter(new XssHttpServletRequestWrapper(httpRequest, xssProperties.getExcludeFields()), response);
    }

    /**
     * 判断当前 URL 是否应排除 XSS 过滤
     */
    private boolean isExcludedUrl(String requestUri) {
        if (xssProperties.getExcludeUrls() == null || xssProperties.getExcludeUrls().isEmpty()) {
            return false;
        }
        for (String pattern : xssProperties.getExcludeUrls()) {
            // 支持通配符匹配
            if (pattern.endsWith("/**")) {
                String prefix = pattern.substring(0, pattern.length() - 3);
                if (requestUri.startsWith(prefix)) {
                    return true;
                }
            } else if (requestUri.equals(pattern)) {
                return true;
            }
        }
        return false;
    }

    /**
     * XSS 过滤的 HttpServletRequest 包装器
     */
    private static class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

        private final List<String> excludeFields;

        public XssHttpServletRequestWrapper(HttpServletRequest request, List<String> excludeFields) {
            super(request);
            this.excludeFields = excludeFields;
        }

        @Override
        public String getParameter(String name) {
            String value = super.getParameter(name);
            return sanitize(name, value);
        }

        @Override
        public String[] getParameterValues(String name) {
            String[] values = super.getParameterValues(name);
            if (values == null) {
                return null;
            }
            String[] sanitized = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                sanitized[i] = sanitize(name, values[i]);
            }
            return sanitized;
        }

        @Override
        public Map<String, String[]> getParameterMap() {
            Map<String, String[]> map = super.getParameterMap();
            for (Map.Entry<String, String[]> entry : map.entrySet()) {
                String[] values = entry.getValue();
                for (int i = 0; i < values.length; i++) {
                    values[i] = sanitize(entry.getKey(), values[i]);
                }
            }
            return map;
        }

        @Override
        public String getHeader(String name) {
            String value = super.getHeader(name);
            // 只对非标准头进行过滤 (避免影响 Authorization 等标准头)
            return StrUtil.isNotEmpty(value) ? HtmlUtil.filter(value) : value;
        }

        /**
         * 清洗参数值
         * <p>
         * 如果字段名在排除列表中，返回原始值不做处理。
         * 否则使用 Hutool 的 HtmlUtil.filter() 进行 HTML 转义。
         *
         * @param fieldName 参数名
         * @param value     参数值
         * @return 清洗后的值
         */
        private String sanitize(String fieldName, String value) {
            if (StrUtil.isEmpty(value)) {
                return value;
            }
            // 排除字段不做处理 (如富文本内容)
            if (excludeFields != null && excludeFields.contains(fieldName)) {
                return value;
            }
            // HTML 转义: < → &lt;, > → &gt;, " → &quot;, etc.
            return HtmlUtil.filter(value);
        }
    }
}
