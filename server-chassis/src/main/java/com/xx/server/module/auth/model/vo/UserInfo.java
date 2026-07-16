package com.xx.server.module.auth.model.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 登录成功返回的用户信息
 * <p>
 * 不包含密码、盐值等敏感字段。
 *
 * @author Pakes
 * @date 2026/07/15
 */
@Data
@Builder
public class UserInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 头像URL */
    private String avatar;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 性别 (0=未知, 1=男, 2=女) */
    private Integer gender;

    /** 角色列表 (如 ["admin", "user"]) */
    private java.util.List<String> roles;

    /** 权限码列表 (如 ["user:add", "user:delete"]) */
    private java.util.List<String> permissions;

    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;
}