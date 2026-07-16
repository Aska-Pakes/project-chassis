package com.xx.server.config;

import com.alibaba.druid.support.jakarta.StatViewServlet;
import com.alibaba.druid.support.jakarta.WebStatFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Druid 数据源监控配置
 * <p>
 * 提供 Druid 内置的 SQL 监控页面 (http://localhost:8080/druid/)
 * 以及 Web-JDBC 关联监控过滤器。
 * <p>
 * 注意: 数据源的主要配置在 application.yml 的 spring.datasource.druid.* 下，
 * druid-spring-boot-3-starter 会自动读取并创建 DataSource。此处只配置监控 UI。
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Configuration
public class DruidConfig {

    /**
     * Druid 监控页面 Servlet
     * <p>
     * 仅在 dev 环境启用 (通过 spring.datasource.druid.stat-view-servlet.enabled 控制)
     * 生产环境应将 enabled 设为 false 或严格限制 allow IP。
     *
     * @return Servlet 注册 Bean
     */
    @Bean
    @ConditionalOnProperty(name = "spring.datasource.druid.stat-view-servlet.enabled", havingValue = "true")
    public ServletRegistrationBean<StatViewServlet> statViewServlet() {
        ServletRegistrationBean<StatViewServlet> bean =
                new ServletRegistrationBean<>(new StatViewServlet(), "/druid/*");

        // 访问控制参数
        bean.addInitParameter("loginUsername", "admin");
        bean.addInitParameter("loginPassword", "admin123");
        // allow: 允许访问的IP白名单 (空=允许所有, 127.0.0.1=仅本机)
        bean.addInitParameter("allow", "127.0.0.1");
        // deny: 拒绝访问的IP黑名单 (优先级高于allow)
        // bean.addInitParameter("deny", "192.168.1.100");

        return bean;
    }

    /**
     * Druid Web 统计过滤器
     * <p>
     * 收集 Web 应用的 JDBC 调用数据，排除静态资源。
     *
     * @return Filter 注册 Bean
     */
    @Bean
    public FilterRegistrationBean<WebStatFilter> webStatFilter() {
        FilterRegistrationBean<WebStatFilter> bean =
                new FilterRegistrationBean<>(new WebStatFilter());
        bean.addUrlPatterns("/*");
        bean.addInitParameter("exclusions",
                "*.js,*.gif,*.jpg,*.png,*.css,*.ico,/druid/*");
        return bean;
    }
}
