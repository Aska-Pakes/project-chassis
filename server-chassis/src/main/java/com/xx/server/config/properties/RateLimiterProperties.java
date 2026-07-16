package com.xx.server.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 限流器配置属性
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Data
@ConfigurationProperties(prefix = "rate-limiter")
public class RateLimiterProperties {

    /** 默认 QPS (每秒许可数) */
    private double defaultRate = 10;

    /** 默认获取许可超时时间 (秒) */
    private long defaultTimeout = 3;

    /** Redis Key 前缀 */
    private String keyPrefix = "rate_limit";
}
