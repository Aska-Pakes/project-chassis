package com.xx.server.common.exception;

import com.xx.server.common.enums.ResultCode;

/**
 * 未认证异常 — HTTP 401
 * <p>
 * 用于表示用户未登录、Token 无效/已过期等场景。
 * 前端收到此异常后应跳转到登录页。
 *
 * @author Pakes
 * @date 2026/07/14
 */
public class UnauthorizedException extends ServiceException {

    private static final long serialVersionUID = 1L;

    public UnauthorizedException() {
        super(ResultCode.UNAUTHORIZED);
    }

    public UnauthorizedException(String message) {
        super(ResultCode.UNAUTHORIZED, message);
    }
}
