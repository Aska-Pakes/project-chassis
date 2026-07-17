package com.xx.server.module.file.service;

import com.xx.server.module.file.enums.FileCategory;
import com.xx.server.module.file.model.vo.FileVO;

import java.io.InputStream;

/**
 * 通用文件服务接口
 * <p>
 * 提供文件上传、删除、获取访问 URL 等基础能力。
 * 所有文件分类（avatar/file/export/temp）复用同一套存储逻辑。
 *
 * @author Pakes
 * @date 2026/07/16
 */
public interface IFileService {

    /**
     * 上传文件
     *
     * @param category     文件分类
     * @param objectKey    对象 key（完整路径，如 avatar/1/2/123/512.webp）
     * @param inputStream  文件流
     * @param contentType  MIME 类型
     * @param originalName 原始文件名
     * @param fileSize     文件大小(字节)
     * @return 文件上传结果
     */
    FileVO upload(FileCategory category, String objectKey, InputStream inputStream,
                  String contentType, String originalName, long fileSize);

    /**
     * 删除文件
     *
     * @param objectKey 对象 key
     */
    void delete(String objectKey);

    /**
     * 获取文件访问 URL
     * <p>
     * 公开读文件 → 直接拼接 URL；私有文件 → 生成 5 分钟有效签名 URL。
     *
     * @param objectKey 对象 key
     * @param category  文件分类
     * @return 可访问的 URL
     */
    String getAccessUrl(String objectKey, FileCategory category);

    /**
     * 获取私有文件的临时签名 URL（可自定义过期时间）
     *
     * @param objectKey      对象 key
     * @param expireSeconds  过期秒数
     * @return 签名 URL
     */
    String getPresignedUrl(String objectKey, int expireSeconds);
}
