package com.xx.server.module.auth.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求 DTO
 *
 * @author Pakes
 * @date 2026/07/15
 */
@Data
public class LoginDTO {

    /** 用户名 */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 密码 */
    @NotBlank(message = "密码不能为空")
    private String password;

    /** 验证码 (预留，后续对接图形验证码) */
    private String captcha;

    /** 验证码UUID (预留) */
    private String captchaUuid;
}