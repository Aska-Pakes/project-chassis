package com.xx.server.module.auth.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Token 刷新请求 DTO
 *
 * @author Pakes
 * @date 2026/07/15
 */
@Data
public class RefreshTokenDTO {

    /** 当前的 refresh_token */
    @NotBlank(message = "refreshToken 不能为空")
    private String refreshToken;
}
