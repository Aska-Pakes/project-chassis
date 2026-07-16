package com.xx.server.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 异步线程池配置属性
 * <p>
 * 可通过 application.yml 的 thread-pool.* 前缀覆盖。
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Data
@ConfigurationProperties(prefix = "thread-pool")
public class ThreadPoolProperties {

    /** 核心线程数 (默认: CPU核数) */
    private int corePoolSize = Runtime.getRuntime().availableProcessors();

    /** 最大线程数 (默认: CPU核数*2) */
    private int maxPoolSize = Runtime.getRuntime().availableProcessors() * 2;

    /** 阻塞队列容量 */
    private int queueCapacity = 200;

    /** 非核心线程空闲存活时间 (秒) */
    private int keepAliveSeconds = 60;
}
