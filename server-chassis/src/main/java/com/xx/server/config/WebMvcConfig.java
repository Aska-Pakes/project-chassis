package com.xx.server.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import com.xx.server.framework.interceptor.LogInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置
 * <p>
 * 注册拦截器、配置静态资源映射和跨域。
 * 跨域配置已拆分到 {@link CorsConfig}。
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private LogInterceptor logInterceptor;

    /**
     * 注册拦截器
     * <p>
     * 拦截器执行顺序由 order() 决定，数值越小越先执行。
     * 1. LogInterceptor (order=1): 记录所有请求日志
     * 2. SaInterceptor (order=2): 鉴权拦截 (未登录/无权限直接抛出异常)
     *
     * @param registry 拦截器注册表
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // ---- 1. 日志拦截器 (所有请求) ----
        registry.addInterceptor(logInterceptor)
                .addPathPatterns("/**")
                .order(1);

        // ---- 2. Sa-Token 鉴权拦截器 ----
        // 使用 Sa-Token 内置的 SaInterceptor，配置路径规则
        registry.addInterceptor(new SaInterceptor(handle -> {
                    // 所有未在 excludePathPatterns 中的路径都需要登录
                    StpUtil.checkLogin();

                    // 可按路径配置角色/权限校验 (粒度更细的鉴权):
                    // SaRouter.match("/admin/**", r -> StpUtil.checkRole("admin"));
                    // SaRouter.match("/system/user/delete", r -> StpUtil.checkPermission("user:delete"));
                }))
                .addPathPatterns("/**")
                .excludePathPatterns(
                        // 认证相关 (无需 access_token)
                        "/auth/login",
                        "/auth/register",
                        "/auth/refresh",
                        "/auth/logout",
                        // 公开接口
                        "/public/**",
                        // Druid监控
                        "/druid/**",
                        // Actuator 健康检查
                        "/actuator/health",
                        "/actuator/info",
                        // Spring Boot 错误页
                        "/error",
                        // 静态资源
                        "/static/**",
                        "/favicon.ico",
                        // Swagger/Knife4j (未来启用时)
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/doc.html"
                )
                .order(2);
    }

    /**
     * 静态资源映射
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");
    }
}
