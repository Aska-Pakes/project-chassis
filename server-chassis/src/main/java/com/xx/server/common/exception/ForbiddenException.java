package com.xx.server.common.exception;

import com.xx.server.common.enums.ResultCode;

/**
 * 无权限异常 — HTTP 403
 * <p>
 * 用于表示用户已登录但无当前操作的权限。
 * 前端收到此异常后可提示"无权访问"或跳转到 403 页面。
 *
 * @author Pakes
 * @date 2026/07/14
 */
public class ForbiddenException extends ServiceException {

    private static final long serialVersionUID = 1L;

    public ForbiddenException() {
        super(ResultCode.FORBIDDEN);
    }

    public ForbiddenException(String message) {
        super(ResultCode.FORBIDDEN, message);
    }
}
