package com.xx.server.module.auth.controller;

import com.xx.server.common.annotation.Log;
import com.xx.server.common.annotation.RateLimiter;
import com.xx.server.common.annotation.RepeatSubmit;
import com.xx.server.common.model.R;
import com.xx.server.module.auth.model.dto.LoginDTO;
import com.xx.server.module.auth.model.dto.LogoutDTO;
import com.xx.server.module.auth.model.dto.RefreshTokenDTO;
import com.xx.server.module.auth.model.dto.RegisterDTO;
import com.xx.server.module.auth.model.vo.AuthResult;
import com.xx.server.module.auth.model.vo.TokenPair;
import com.xx.server.module.auth.service.ISysUserService;
import com.xx.server.module.auth.service.ITokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器
 * <p>
 * 提供登录、注册、登出、Token 刷新等认证相关接口。
 * <p>
 * 依赖:
 * <ul>
 *   <li>{@link ISysUserService} — 用户业务（登录/注册/登出）</li>
 *   <li>{@link ITokenService} — Token 生命周期（签发/刷新）</li>
 * </ul>
 *
 * @author Pakes
 * @date 2026/07/15
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final ISysUserService sysUserService;
    private final ITokenService tokenService;

    // ==================== 登录 ====================

    /**
     * 用户登录
     * <p>
     * 校验用户名密码，返回:
     * <ul>
     *   <li>token — access_token，短过期 (2小时)，用于业务接口鉴权</li>
     *   <li>refreshToken — 刷新令牌，长过期 (7天)，用于无感刷新 access_token</li>
     *   <li>userInfo — 用户基本信息</li>
     * </ul>
     */
    @Log(value = "用户登录", saveParams = false)
    @PostMapping("/login")
    public R<AuthResult> login(@Valid @RequestBody LoginDTO dto) {
        AuthResult result = sysUserService.login(dto);
        return R.ok("登录成功", result);
    }

    // ==================== 注册 ====================

    /**
     * 用户注册
     * <p>
     * 注册成功后自动登录，直接返回 token 和用户信息。
     * <p>
     * 防护: @RepeatSubmit 防连点，@RateLimiter 防脚本批量注册，
     * @Log(saveParams=false) 不记录明文密码。
     */
    @RepeatSubmit(interval = 5000, message = "请勿重复提交注册")
    @RateLimiter(key = "register", rate = 3, rateInterval = 60)
    @Log(value = "用户注册", saveParams = false)
    @PostMapping("/register")
    public R<AuthResult> register(@Valid @RequestBody RegisterDTO dto) {
        AuthResult result = sysUserService.register(dto);
        return R.ok("注册成功", result);
    }

    // ==================== 登出 ====================

    /**
     * 退出登录
     * <p>
     * 使用 refresh_token（而非 access_token）作为凭证，因为:
     * <ul>
     *   <li>access_token 可能已过期（用户正是因此想退出）</li>
     *   <li>refresh_token 长过期（7天），几乎不会在退出时已失效</li>
     *   <li>通过 refresh_token 找 userId，删 token + 杀会话</li>
     * </ul>
     * <p>
     * 无需 Authorization header — 该接口被排除在 Sa-Token 拦截器之外。
     */
    @Log(value = "用户登出")
    @PostMapping("/logout")
    public R<Void> logout(@RequestBody(required = false) LogoutDTO body) {
        String refreshToken = (body != null) ? body.getRefreshToken() : null;
        tokenService.logoutByRefreshToken(refreshToken);
        return R.ok("已退出登录");
    }

    // ==================== Token 刷新 ====================

    /**
     * 刷新 access_token（无感刷新）
     * <p>
     * 使用长过期（7天）的 refresh_token 换取新的 access_token + 新的 refresh_token。
     * <p>
     * <b>滚动替换策略:</b> 每次刷新后旧 refresh_token 立即作废，签发新 refresh_token。
     * 这保证了:
     * <ul>
     *   <li>refresh_token 一次一换，泄漏的旧 token 无法复用</li>
     *   <li>只要用户在 7 天内刷新过，就能一直保持登录态</li>
     *   <li>7 天内没有任何刷新的设备需要重新登录</li>
     * </ul>
     * <p>
     * 前端使用方式:
     * <pre>{@code
     * // 在 axios 响应拦截器中，当 401 时自动刷新:
     * if (error.response.status === 401) {
     *   const { token, refreshToken } = await refreshToken(oldRefreshToken);
     *   store.commit('setToken', { token, refreshToken });
     *   error.config.headers.Authorization = `Bearer ${token}`;
     *   return axios.request(error.config);  // 重试原请求
     * }
     * }</pre>
     *
     * @param dto 当前 refresh_token
     * @return 新的 token 对（不含 userInfo，减少开销）
     */
    @RateLimiter(key = "refresh", rate = 10, rateInterval = 60)
    @Log(value = "刷新Token")
    @PostMapping("/refresh")
    public R<TokenPair> refreshToken(@Valid @RequestBody RefreshTokenDTO dto) {
        TokenPair result = tokenService.refreshAccessToken(dto.getRefreshToken());
        return R.ok("Token 已刷新", result);
    }
}
