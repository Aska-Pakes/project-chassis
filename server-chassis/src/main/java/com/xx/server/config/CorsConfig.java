package com.xx.server.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

/**
 * CORS 跨域配置 — 基于 Filter 实现
 * <p>
 * 使用 {@link CorsFilter} 而非 {@code addCorsMappings}，确保:
 * <ul>
 *   <li>预检请求 (OPTIONS) 在 Filter 层直接返回 200，不被拦截器拦截</li>
 *   <li>所有响应（含异常响应）都携带 CORS 头，浏览器不会误报跨域错误</li>
 * </ul>
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Configuration
public class CorsConfig {

    @Value("${cors.allowed-origins:*}")
    private String allowedOrigins;

    @Value("${cors.allowed-methods:GET,POST,PUT,DELETE,OPTIONS}")
    private String allowedMethods;

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        // 允许的源站（多个逗号分隔；生产环境应列出具体域名）
        config.setAllowedOriginPatterns(List.of(allowedOrigins.split(",")));
        // 允许的 HTTP 方法
        config.setAllowedMethods(List.of(allowedMethods.split(",")));
        // 允许的请求头（包括 Authorization）
        config.setAllowedHeaders(List.of("*"));
        // 允许前端携带 Cookie / Authorization header
        config.setAllowCredentials(true);
        // 预检请求缓存时间（秒）：1小时内同一 URL 不再发预检
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
