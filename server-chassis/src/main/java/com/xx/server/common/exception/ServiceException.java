package com.xx.server.common.exception;

import com.xx.server.common.enums.ResultCode;
import lombok.Getter;

import java.io.Serial;

/**
 * 业务异常基类 (抽象)
 * <p>
 * 所有业务层抛出的异常都应继承此类或其子类。
 * 全局异常处理器会按子类类型分别处理，映射为对应的 HTTP 状态码和业务码。
 * <p>
 * 异常层次结构:
 * <pre>
 * RuntimeException
 * └── ServiceException (抽象基类)
 *     ├── BusinessException       → 400 业务规则违反
 *     ├── UnauthorizedException   → 401 未认证
 *     ├── ForbiddenException      → 403 无权限
 *     └── SystemException         → 500 系统内部错误
 * </pre>
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Getter
public abstract class ServiceException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 业务状态码 */
    private final int code;

    /** 错误消息 */
    private final String message;

    /**
     * 使用 ResultCode 构造
     * @param resultCode 响应状态码枚举
     */
    protected ServiceException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }

    /**
     * 使用 ResultCode + 自定义消息构造
     * @param resultCode 响应状态码枚举
     * @param customMessage 覆盖枚举中的默认消息
     */
    protected ServiceException(ResultCode resultCode, String customMessage) {
        super(customMessage);
        this.code = resultCode.getCode();
        this.message = customMessage;
    }

    /**
     * 使用自定义 code + message 构造 (用于非标准枚举的错误)
     * @param code 错误码
     * @param message 错误消息
     */
    protected ServiceException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }
}
