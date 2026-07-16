package com.xx.server.module.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xx.server.module.auth.entity.SysUser;
import com.xx.server.module.auth.model.dto.LoginDTO;
import com.xx.server.module.auth.model.dto.RegisterDTO;
import com.xx.server.module.auth.model.vo.AuthResult;

/**
 * 用户服务接口
 *
 * @author Pakes
 * @date 2026/07/15
 */
public interface ISysUserService extends IService<SysUser> {

    /**
     * 用户登录
     * <p>
     * 校验用户名密码，通过后生成 access_token (短过期) 和 refresh_token (长过期)，
     * 更新最后登录时间和IP。
     *
     * @param dto 登录请求 (username + password + captcha)
     * @return 登录结果 (token / refreshToken / userInfo)
     */
    AuthResult login(LoginDTO dto);

    /**
     * 用户注册
     * <p>
     * 注册成功后自动登录，直接返回 token 和用户信息，避免用户注册完还要跳登录页。
     *
     * @param dto 注册请求 (username + password + confirmPassword)
     * @return 登录结果 (token / refreshToken / userInfo)
     */
    AuthResult register(RegisterDTO dto);

    /**
     * 根据用户名查询用户 (用于登录校验)
     *
     * @param username 用户名
     * @return 用户实体, 不存在返回 null
     */
    SysUser getByUsername(String username);
}