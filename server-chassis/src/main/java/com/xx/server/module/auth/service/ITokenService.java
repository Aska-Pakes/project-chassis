package com.xx.server.module.auth.service;

import com.xx.server.module.auth.model.vo.AuthResult;
import com.xx.server.module.auth.model.vo.TokenPair;

/**
 * Token 服务接口 — 管理 access_token 和 refresh_token 的全生命周期
 *
 * @author Pakes
 * @date 2026/07/15
 */
public interface ITokenService {

    /**
     * 签发新 token（登录/注册成功后调用）
     *
     * @param userId 用户ID
     * @return 包含 access_token + refresh_token + userInfo 的完整认证结果
     */
    AuthResult issueTokens(Long userId);

    /**
     * 刷新 access_token（无感刷新）
     * <p>
     * 校验 refresh_token 有效性后，作废旧 token，签发新的 token 对。
     * 只返回 token + refreshToken，不返回 userInfo（减少开销）。
     *
     * @param refreshToken 客户端传来的 refresh_token
     * @return 新的 token 对
     */
    TokenPair refreshAccessToken(String refreshToken);

    /**
     * 通过 refresh_token 退出登录
     * <p>
     * 不依赖 access_token（可能已过期），直接通过 refresh_token 找到 userId，
     * 删除该 refresh_token 并销毁用户所有 Sa-Token 会话。
     * <p>
     * refresh_token 已过期/不存在时静默成功（幂等）。
     *
     * @param refreshToken 客户端传来的 refresh_token
     */
    void logoutByRefreshToken(String refreshToken);

    /**
     * 删除指定 refresh_token（精确登出某设备）
     *
     * @param userId       用户ID
     * @param refreshToken refresh_token 值
     */
    void removeRefreshToken(Long userId, String refreshToken);

    /**
     * 清除用户所有 refresh_token（全设备登出 / 重新登录前调用）
     *
     * @param userId 用户ID
     */
    void cleanAllRefreshTokens(Long userId);
}
