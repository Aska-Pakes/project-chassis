package com.xx.server.common.constant;

/**
 * 全局常量定义
 * <p>
 * 所有魔数、硬编码字符串统一在此收敛，提高可维护性。
 * 按模块/功能分组，使用内部类或常量子类组织。
 *
 * @author Pakes
 * @date 2026/07/14
 */
public final class Constants {

    private Constants() {
        // 工具类，禁止实例化
    }

    /* ==================== Redis 缓存 Key 前缀 ==================== */
    /** 防重复提交 */
    public static final String REPEAT_SUBMIT_KEY = "repeat_submit";
    /** 限流 */
    public static final String RATE_LIMIT_KEY = "rate_limit";
    /** 分布式锁 */
    public static final String DISTRIBUTED_LOCK_KEY = "distributed_lock";
    /** 用户 Token 黑名单 (主动登出) */
    public static final String TOKEN_BLACKLIST_KEY = "token_blacklist";
    /** 验证码 */
    public static final String CAPTCHA_KEY = "captcha";

    /* ==================== 正则表达式 ==================== */
    /** 手机号 (中国大陆) */
    public static final String REGEX_PHONE = "^1[3-9]\\d{9}$";
    /** 邮箱 */
    public static final String REGEX_EMAIL = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    /** 身份证 (18位) */
    public static final String REGEX_ID_CARD = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[0-9Xx]$";

    /* ==================== 用户状态 ==================== */
    /** 正常 */
    public static final int USER_STATUS_ENABLED = 1;
    /** 禁用 */
    public static final int USER_STATUS_DISABLED = 0;

    /* ==================== 逻辑删除 ==================== */
    /** 未删除 */
    public static final int NOT_DELETED = 0;
    /** 已删除 */
    public static final int IS_DELETED = 1;

    /* ==================== 通用 ==================== */
    /** 系统用户 ID (用于表示系统自动操作) */
    public static final long SYSTEM_USER_ID = 0L;
    /** 默认密码 */
    public static final String DEFAULT_PASSWORD = "123456";
    /** 未分类/根节点 ID */
    public static final long ROOT_ID = 0L;
}
