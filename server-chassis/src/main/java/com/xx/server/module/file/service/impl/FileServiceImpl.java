package com.xx.server.module.file.service.impl;

import com.xx.server.module.file.config.MinioProperties;
import com.xx.server.module.file.enums.FileCategory;
import com.xx.server.module.file.model.vo.FileVO;
import com.xx.server.module.file.service.IFileService;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.concurrent.TimeUnit;

/**
 * 通用文件服务实现
 * <p>
 * 封装 MinIO SDK 操作，所有分类复用。头像/文件/导出/临时 都经过此服务存储。
 *
 * @author Pakes
 * @date 2026/07/16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements IFileService {

    private final MinioClient minioClient;
    private final MinioProperties properties;

    @Override
    public FileVO upload(FileCategory category, String objectKey, InputStream inputStream,
                         String contentType, String originalName, long fileSize) {
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .stream(inputStream, fileSize, -1)
                    .contentType(contentType)
                    .build());

            String url = getAccessUrl(objectKey, category);

            log.info("[FILE] 上传成功: category={}, key={}, size={}",
                    category.getPrefix(), objectKey, fileSize);

            return FileVO.builder()
                    .objectKey(objectKey)
                    .originalName(originalName)
                    .fileSize(fileSize)
                    .mimeType(contentType)
                    .url(url)
                    .build();

        } catch (Exception e) {
            log.error("[FILE] 上传失败: key={}, error={}", objectKey, e.getMessage(), e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public void delete(String objectKey) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .build());
            log.info("[FILE] 已删除: key={}", objectKey);
        } catch (Exception e) {
            log.error("[FILE] 删除失败: key={}, error={}", objectKey, e.getMessage());
            // 删除失败不影响主流程，文件会自然过期
        }
    }

    @Override
    public String getAccessUrl(String objectKey, FileCategory category) {
        if (category.isPublicRead()) {
            // 公开文件直接拼接 URL
            return properties.getEndpoint() + "/" + properties.getBucket() + "/" + objectKey;
        }
        // 私有文件生成签名 URL（默认 5 分钟）
        return getPresignedUrl(objectKey, 300);
    }

    @Override
    public String getPresignedUrl(String objectKey, int expireSeconds) {
        try {
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .expiry(expireSeconds, TimeUnit.SECONDS)
                    .build());
        } catch (Exception e) {
            log.error("[FILE] 生成签名 URL 失败: key={}, error={}", objectKey, e.getMessage());
            return null;
        }
    }
}
