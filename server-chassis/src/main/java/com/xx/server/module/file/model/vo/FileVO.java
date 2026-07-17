package com.xx.server.module.file.model.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 文件上传响应
 *
 * @author Pakes
 * @date 2026/07/16
 */
@Data
@Builder
public class FileVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** MinIO 中的对象 key（如 avatar/1/2/123/512.webp） */
    private String objectKey;

    /** 原始文件名 */
    private String originalName;

    /** 文件大小(字节) */
    private long fileSize;

    /** MIME 类型 */
    private String mimeType;

    /** 公开读则为直接访问 URL，私有则为签名 URL */
    private String url;

    /** 如果是头像，额外返回各尺寸 URL */
//    private AvatarUrls avatarUrls;

//    @Data
//    @Builder
//    public static class AvatarUrls implements Serializable {
//        @Serial
//        private static final long serialVersionUID = 1L;
//
//        private String size512;
//        private String size128;
//        private String size48;
//    }
}
