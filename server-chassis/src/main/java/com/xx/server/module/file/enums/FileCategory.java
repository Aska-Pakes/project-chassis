package com.xx.server.module.file.enums;

import lombok.Getter;

/**
 * 文件分类枚举 — 决定存储路径前缀和访问策略
 *
 * @author Pakes
 * @date 2026/07/16
 */
@Getter
public enum FileCategory {

    /** 头像 — 公开读，多尺寸，固定文件名覆盖 */
    AVATAR("avatar", true),

    /** 通用文件 — 私密，签名 URL 鉴权，按月份归档 */
    FILE("file", false),

    /** 导出文件 — 私密，签名 URL 鉴权，按天归档，定时清理 */
    EXPORT("export", false),

    /** 临时文件 — 私密，24h 自动过期 */
    TEMP("temp", false);

    /** 存储路径前缀 */
    private final String prefix;

    /** 是否公开读 */
    private final boolean publicRead;

    FileCategory(String prefix, boolean publicRead) {
        this.prefix = prefix;
        this.publicRead = publicRead;
    }
}
