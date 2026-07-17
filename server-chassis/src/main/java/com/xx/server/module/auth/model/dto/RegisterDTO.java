package com.xx.server.module.auth.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 注册请求 DTO
 *
 * @author Pakes
 * @date 2026/07/15
 */
@Data
public class RegisterDTO {

    /** 用户名 */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 32, message = "用户名长度需在2-32个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
    private String username;

    /** 登录密码 */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度需在6-32个字符之间")
    @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d).{6,32}$", message = "密码必须包含字母和数字")
    private String password;

    /** 确认密码 — 必须与 password 一致 */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    /** 昵称 */
    @NotBlank(message = "昵称不能为空")
    @Size(min = 2, max = 10, message = "昵称长度需在2-10个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "昵称只能包含字母、数字和下划线")
    private String nickname;
}
