package com.xx.server.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * XSS 过滤器配置属性
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Data
@ConfigurationProperties(prefix = "xss")
public class XssProperties {

    /** 是否启用 XSS 过滤 (默认启用) */
    private boolean enabled = true;

    /** 排除的 URL 路径 (如 "/api/v1/content/**") */
    private List<String> excludeUrls = new ArrayList<>();

    /** 排除的参数字段名 (如 "content", "description") */
    private List<String> excludeFields = new ArrayList<>();
}
