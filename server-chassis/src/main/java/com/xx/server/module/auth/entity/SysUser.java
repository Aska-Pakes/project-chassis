package com.xx.server.module.auth.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xx.server.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统用户实体
 * <p>
 * 扩展了 BaseEntity (id, createTime, updateTime, createBy, updateBy, isDeleted, version)，
 * 新增用户特有字段: 用户名、密码、昵称、邮箱、手机号等。
 *
 * @author Pakes
 * @date 2026/07/15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 用户名 (唯一, 用于登录) */
    private String username;

    /** BCrypt 加密后的密码 */
    private String password;

    /** 用户昵称 */
    private String nickname;

    /** 头像 URL */
    private String avatar;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 性别 (0=未知, 1=男, 2=女) */
    private Integer gender;

    /** 账号状态 (1=正常, 0=禁用) */
    private Integer status;

    /** 最后登录IP */
    private String lastLoginIp;

    /** 最后登录时间 */
    private java.time.LocalDateTime lastLoginTime;
}