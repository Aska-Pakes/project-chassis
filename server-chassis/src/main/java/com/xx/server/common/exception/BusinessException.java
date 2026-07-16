package com.xx.server.common.exception;

import com.xx.server.common.enums.ResultCode;

/**
 * 业务逻辑异常 — HTTP 400
 * <p>
 * 用于表示业务规则校验失败、数据不符合预期等场景。
 * 例如：用户名已存在、订单状态不正确、余额不足等。
 *
 * @author Pakes
 * @date 2026/07/14
 */
public class BusinessException extends ServiceException {

    private static final long serialVersionUID = 1L;

    public BusinessException(ResultCode resultCode) {
        super(resultCode);
    }

    public BusinessException(ResultCode resultCode, String customMessage) {
        super(resultCode, customMessage);
    }

    public BusinessException(String message) {
        super(ResultCode.BAD_REQUEST.getCode(), message);
    }
}
