package com.xx.server.module.file.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * MinIO 配置属性
 *
 * @author Pakes
 * @date 2026/07/16
 */
@Data
@Component
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {

    /** MinIO 服务地址 */
    private String endpoint = "http://localhost:9000";

    /** 访问密钥 */
    private String accessKey = "admin";

    /** 秘密密钥 */
    private String secretKey = "admin123456";

    /** 默认 Bucket 名称 */
    private String bucket = "project-chassis";
}
