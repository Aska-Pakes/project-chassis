package com.xx.server.module.auth.model.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Token 对（刷新接口轻量返回值）
 * <p>
 * 只包含 token 和 refreshToken，不携带 userInfo。
 * 用于 /auth/refresh 返回，减少不必要的网络开销。
 *
 * @author Pakes
 * @date 2026/07/15
 */
@Data
@Builder
public class TokenPair implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 短过期 access_token */
    private String token;

    /** 长过期 refresh_token（滚动替换后新的） */
    private String refreshToken;
}
