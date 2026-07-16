package com.xx.server.common.exception;

import com.xx.server.common.enums.ResultCode;

/**
 * 系统内部异常 — HTTP 500
 * <p>
 * 用于表示服务器内部错误，如数据库连接失败、第三方服务调用异常等。
 * 抛出此异常时全局异常处理器会记录完整堆栈日志，但只向前端返回脱敏后的错误信息。
 *
 * @author Pakes
 * @date 2026/07/14
 */
public class SystemException extends ServiceException {

    private static final long serialVersionUID = 1L;

    /** 原始异常 (用于日志记录) */
    private final Throwable cause;

    public SystemException(String message) {
        super(ResultCode.INTERNAL_ERROR, message);
        this.cause = null;
    }

    public SystemException(String message, Throwable cause) {
        super(ResultCode.INTERNAL_ERROR, message);
        this.cause = cause;
    }

    @Override
    public synchronized Throwable getCause() {
        return cause != null ? cause : super.getCause();
    }
}
