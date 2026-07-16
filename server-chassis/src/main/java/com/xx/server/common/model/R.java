package com.xx.server.common.model;

import com.xx.server.common.enums.ResultCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 统一响应结果包装器
 * <p>
 * 所有 Controller 的返回值都使用此类包装，确保前端收到统一格式的 JSON：
 * <pre>{@code
 * {
 *   "code": 200,
 *   "message": "操作成功",
 *   "data": { ... },
 *   "timestamp": 1720924800000
 * }
 * }</pre>
 *
 * @param <T> 响应数据的类型
 * @author Pakes
 * @date 2026/07/14
 */
@Getter
@Setter
public class R<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** HTTP 业务状态码 */
    private int code;

    /** 状态描述信息 */
    private String message;

    /** 响应数据体 */
    private T data;

    /** 响应时间戳 (毫秒) */
    private long timestamp;

    /* ====== 私有构造函数 (强制使用静态工厂方法) ====== */

    private R() {
        this.timestamp = System.currentTimeMillis();
    }

    private R(int code, String message) {
        this();
        this.code = code;
        this.message = message;
    }

    private R(int code, String message, T data) {
        this(code, message);
        this.data = data;
    }

    /* ====== 成功响应 (code=200) ====== */

    /** @return 无数据的成功响应 */
    public static <T> R<T> ok() {
        return new R<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage());
    }

    /** @param data 响应数据 */
    public static <T> R<T> ok(T data) {
        return new R<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    /** @param message 自定义成功消息 */
    public static <T> R<T> ok(String message) {
        return new R<>(ResultCode.SUCCESS.getCode(), message);
    }

    /** @param message 自定义消息 @param data 响应数据 */
    public static <T> R<T> ok(String message, T data) {
        return new R<>(ResultCode.SUCCESS.getCode(), message, data);
    }

    /* ====== 失败响应 ====== */

    /** @param resultCode 响应码枚举 */
    public static <T> R<T> fail(ResultCode resultCode) {
        return new R<>(resultCode.getCode(), resultCode.getMessage());
    }

    /** @param resultCode 响应码枚举 @param message 自定义错误消息 (覆盖枚举默认消息) */
    public static <T> R<T> fail(ResultCode resultCode, String message) {
        return new R<>(resultCode.getCode(), message);
    }

    /** @param code 自定义错误码 @param message 错误消息 */
    public static <T> R<T> fail(int code, String message) {
        return new R<>(code, message);
    }

    /** @param message 错误消息 (code 默认 500) */
    public static <T> R<T> fail(String message) {
        return new R<>(ResultCode.INTERNAL_ERROR.getCode(), message);
    }

    /* ====== 便捷方法 ====== */

    /**
     * 判断当前响应是否成功
     * @return true=成功 (code==200)
     */
    public boolean isSuccess() {
        return this.code == ResultCode.SUCCESS.getCode();
    }
}
