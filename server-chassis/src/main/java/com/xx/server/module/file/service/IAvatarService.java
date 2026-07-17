package com.xx.server.module.file.service;

import com.xx.server.module.file.model.vo.FileVO;

/**
 * 头像服务接口
 * <p>
 * 负责头像的上传、多尺寸处理和旧文件清理。
 * 头像固定生成 3 个尺寸: 512×512、128×128、48×48，格式统一为 WebP。
 *
 * @author Pakes
 * @date 2026/07/16
 */
public interface IAvatarService {

    /** 头像尺寸 (边长, px): 512×512, 256×256, 48×48 */
    int SIZE_512 = 512;
    int SIZE_256 = 256;
    int SIZE_48 = 48;

    /** 头像最大原始文件大小 */
    long MAX_SIZE = 2 * 1024 * 1024;  // 2MB

    /** 头像允许的格式 */
    String[] ALLOWED_TYPES = {"image/png", "image/jpeg", "image/webp"};

    /**
     * 上传用户头像
     * <p>
     * 处理流程:
     * <ol>
     *   <li>文件类型检测（魔数，非扩展名）</li>
     *   <li>使用 Thumbnailator 生成 512/128/48 三种尺寸 WebP</li>
     *   <li>上传至 MinIO avatar/{userId%100}/{userId}/ 目录</li>
     *   <li>更新用户表的 avatar 字段</li>
     *   <li>异步删除旧头像文件</li>
     * </ol>
     *
     * @param userId         用户ID
     * @param originalBytes  原始文件字节数组
     * @param originalName   原始文件名
     * @return 上传结果（含各尺寸 URL）
     */
    FileVO uploadAvatar(Long userId, byte[] originalBytes, String originalName);
}
