package com.xx.server.module.auth.model.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 登录认证响应
 * <p>
 * 包含:
 * <ul>
 *   <li>token — 短过期 access_token (默认2小时), 用于接口鉴权</li>
 *   <li>refreshToken — 长过期刷新令牌 (默认30天), 用于无感刷新 access_token</li>
 *   <li>userInfo — 用户基本信息</li>
 * </ul>
 *
 * @author Pakes
 * @date 2026/07/15
 */
@Data
@Builder
public class AuthResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 短过期 access token (Header: Authorization: Bearer <token>) */
    private String token;

    /** 长过期刷新 token — 用于无感刷新 access_token */
    private String refreshToken;

    /** 用户基本信息 */
    private UserInfo userInfo;
}