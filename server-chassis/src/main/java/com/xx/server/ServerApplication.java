package com.xx.server;

import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Spring Boot 应用程序入口
 * <p>
 * 注解说明:
 * <ul>
 *   <li>{@code @SpringBootApplication}: 组合注解，等同于 @Configuration + @EnableAutoConfiguration + @ComponentScan</li>
 *   <li>{@code @EnableScheduling}: 启用 Spring 定时任务 (配合 @Scheduled 使用)</li>
 *   <li>{@code @EnableAsync}: 启用 Spring 异步方法 (配合 @Async 使用，需自定义线程池)</li>
 *   <li>{@code @MapperScan}: 已在 {@link com.xx.server.config.MybatisPlusConfig} 中声明，此处无需重复</li>
 * </ul>
 * <p>
 * 启动方式:
 * <ul>
 *   <li>IDE: 直接运行 main 方法</li>
 *   <li>命令行: {@code mvn spring-boot:run}</li>
 *   <li>部署: {@code java -jar server-chassis.jar --spring.profiles.active=prod}</li>
 * </ul>
 *
 * @author Pakes
 * @date 2026/07/14
 */
@SpringBootApplication
@EnableScheduling
@EnableAsync
public class ServerApplication {

    /**
     * 应用启动入口
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ServerApplication.class);
        // 设置 Banner 模式 (在 console 显示自定义 banner.txt)
        app.setBannerMode(Banner.Mode.CONSOLE);
        // 启动应用
        app.run(args);
    }
}
