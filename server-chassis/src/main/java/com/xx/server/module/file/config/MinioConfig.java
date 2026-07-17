package com.xx.server.module.file.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.SetBucketPolicyArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

/**
 * MinIO 客户端配置 — 初始化 Client Bean + 自动创建 Bucket
 * <p>
 * 启动后自动检查并创建 Bucket，为 avatar/ 前缀设置公开读策略。
 * 私有文件（file/、export/、temp/）不设公开策略，通过签名 URL 访问。
 *
 * @author Pakes
 * @date 2026/07/16
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class MinioConfig {

    private final MinioProperties properties;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(properties.getEndpoint())
                .credentials(properties.getAccessKey(), properties.getSecretKey())
                .build();
    }

    /**
     * 应用启动后初始化 Bucket 和访问策略
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initBucket() {
        String bucket = properties.getBucket();
        try {
            MinioClient client = minioClient();
            boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                log.info("[MINIO] Bucket '{}' 创建成功", bucket);
            }

            // avatar 前缀下所有文件公开可读
            String policy = """
                {
                  "Version": "2012-10-17",
                  "Statement": [{
                    "Effect": "Allow",
                    "Principal": {"AWS": ["*"]},
                    "Action": ["s3:GetObject"],
                    "Resource": ["arn:aws:s3:::%s/avatar/*"]
                  }]
                }""".formatted(bucket);

            client.setBucketPolicy(SetBucketPolicyArgs.builder()
                    .bucket(bucket)
                    .config(policy)
                    .build());

            log.info("[MINIO] Bucket '{}' 策略已配置: avatar/* → 公开读", bucket);
        } catch (Exception e) {
            log.error("[MINIO] Bucket 初始化失败: {}", e.getMessage(), e);
        }
    }
}
