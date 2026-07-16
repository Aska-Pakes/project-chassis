package com.xx.server.module.auth.model.dto;

import lombok.Data;

/**
 * 退出登录请求 DTO
 * <p>
 * refreshToken 不标记 @NotBlank：token 已过期时前端可能传不上来，
 * 服务端对缺失/空白做幂等处理。
 *
 * @author Pakes
 * @date 2026/07/15
 */
@Data
public class LogoutDTO {

    /** 要清除的 refresh_token（可选，不传则静默成功） */
    private String refreshToken;
}
