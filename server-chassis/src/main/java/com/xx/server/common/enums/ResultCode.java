package com.xx.server.common.enums;

import lombok.Getter;

/**
 * 统一响应状态码枚举
 * <p>
 * 编码规则：
 * - 200：成功
 * - 400~599：与 HTTP 状态码对齐，用于框架/基础设施层错误
 * - 10001+：业务错误码，按模块分段 (如 100xx=用户, 200xx=订单, ...)
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Getter
public enum ResultCode {

    /* ====== 成功 ====== */
    SUCCESS(200, "操作成功"),

    /* ====== HTTP 标准错误码 (框架层) ====== */
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或Token已过期"),
    FORBIDDEN(403, "没有访问权限"),
    NOT_FOUND(404, "请求资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方式不支持"),
    CONFLICT(409, "数据冲突"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    /* ====== 业务错误码 1xxxx (用户/认证模块) ====== */
    USER_NOT_FOUND(10001, "用户不存在"),
    USER_PASSWORD_ERROR(10002, "用户名或密码错误"),
    USER_ACCOUNT_LOCKED(10003, "账号已被锁定"),
    USER_ACCOUNT_DISABLED(10004, "账号已被禁用"),
    USER_ACCOUNT_EXISTS(10005, "账号已存在"),

    /* ====== 业务错误码 2xxxx (系统/基础设施) ====== */
    DUPLICATE_SUBMIT(20001, "请勿重复提交"),
    RATE_LIMIT_EXCEEDED(20002, "请求过于频繁，请稍后再试"),
    DISTRIBUTED_LOCK_FAILED(20003, "操作正在进行中，请稍后重试"),
    FILE_UPLOAD_FAILED(20004, "文件上传失败"),
    FILE_SIZE_EXCEEDED(20005, "文件大小超出限制"),

    ;

    /** 状态码 */
    private final int code;
    /** 描述信息 */
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 根据code查找对应的枚举值
     *
     * @param code 状态码
     * @return 匹配的枚举值，找不到返回 null
     */
    public static ResultCode of(int code) {
        for (ResultCode value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        return null;
    }
}
