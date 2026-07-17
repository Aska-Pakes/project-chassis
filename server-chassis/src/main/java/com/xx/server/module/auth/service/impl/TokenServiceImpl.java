package com.xx.server.module.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.xx.server.common.exception.UnauthorizedException;
import com.xx.server.common.util.RedisUtils;
import com.xx.server.module.auth.entity.SysUser;
import com.xx.server.module.auth.mapper.SysUserMapper;
import com.xx.server.module.auth.model.vo.AuthResult;
import com.xx.server.module.auth.model.vo.TokenPair;
import com.xx.server.module.auth.model.vo.UserInfo;
import com.xx.server.module.auth.service.ITokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Token 服务实现 — 负责 access_token 和 refresh_token 的签发、刷新、删除
 * <p>
 * 设计要点:
 * <ul>
 *   <li>access_token — Sa-Token 管理，短过期（2小时），每次刷新/登录重新签发</li>
 *   <li>refresh_token — Redis 管理，长过期（7天），刷新时滚动替换（旧 token 作废）</li>
 *   <li>Redis Set 追踪每个用户的所有 refresh_token，支持精确删除和批量清理</li>
 * </ul>
 *
 * @author Pakes
 * @date 2026/07/15
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements ITokenService {

    /** access_token 过期时间 (2小时 = 7200秒) */
    static final long ACCESS_TOKEN_TIMEOUT = 7200L;

    /** refresh_token 过期时间 (7天 = 604800秒) */
    static final long REFRESH_TOKEN_TIMEOUT = 604800L;

    /** Redis 中 refresh token 的 key 前缀 */
    private static final String REFRESH_TOKEN_PREFIX = "auth:refresh:";

    /** Redis 中用户所有 refresh_token 的 Set key 前缀 */
    private static final String REFRESH_USER_SET_PREFIX = "auth:refresh:user:";

    private final RedisUtils redisUtils;
    private final SysUserMapper sysUserMapper;

    @Override
    public AuthResult issueTokens(Long userId) {
        // 1. 清除旧 refresh_token（重新登录时使旧设备 token 失效）
        cleanAllRefreshTokens(userId);

        // 2. Sa-Token 登录 — 生成短期 access_token
        StpUtil.login(userId, ACCESS_TOKEN_TIMEOUT);
        String accessToken = StpUtil.getTokenInfo().getTokenValue();

        // 3. 生成长期 refresh_token 并存入 Redis
        String refreshToken = generateAndSaveRefreshToken(userId);

        // 4. 组装用户信息
        SysUser user = sysUserMapper.selectById(userId);
        UserInfo userInfo = buildUserInfo(user);

        return AuthResult.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .userInfo(userInfo)
                .build();
    }

    @Override
    public TokenPair refreshAccessToken(String refreshToken) {
        // 1. 校验 refresh_token 有效性
        String redisKey = REFRESH_TOKEN_PREFIX + refreshToken;
        String userIdStr = redisUtils.get(redisKey);
        if (StrUtil.isBlank(userIdStr)) {
            log.warn("[TOKEN] refresh_token 无效或已过期: {}", refreshToken.substring(0, 8));
            throw new UnauthorizedException("refreshToken 无效或已过期，请重新登录");
        }

        Long userId = Long.valueOf(userIdStr);

        // 2. 先使当前登录的旧 session 失效
        try {
            StpUtil.logout(userId);
        } catch (Exception ignored) {
            // 旧 session 可能已经不存在，忽略
        }

        // 3. 删除旧的 refresh_token（滚动替换：一次 refresh_token 只能用一次）
        redisUtils.delete(redisKey);
        redisUtils.sRemove(REFRESH_USER_SET_PREFIX + userId, refreshToken);

        // 4. 签发新的 access_token
        StpUtil.login(userId, ACCESS_TOKEN_TIMEOUT);
        String newAccessToken = StpUtil.getTokenInfo().getTokenValue();

        // 5. 签发新的 refresh_token
        String newRefreshToken = generateAndSaveRefreshToken(userId);

        log.info("[TOKEN] 用户 {} 刷新 token 成功", userId);

        return TokenPair.builder()
                .token(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    @Override
    public void removeRefreshToken(Long userId, String refreshToken) {
        if (StrUtil.isBlank(refreshToken)) {
            return;
        }
        redisUtils.delete(REFRESH_TOKEN_PREFIX + refreshToken);
        redisUtils.sRemove(REFRESH_USER_SET_PREFIX + userId, refreshToken);
        log.info("[TOKEN] 已删除用户 {} 的 refresh_token: {}", userId, refreshToken.substring(0, 8));
    }

    @Override
    public void logoutByRefreshToken(String refreshToken) {
        if (StrUtil.isBlank(refreshToken)) {
            log.info("[LOGOUT] refresh_token 为空，忽略");
            return;
        }

        // 1. 从 Redis 取出 userId
        String redisKey = REFRESH_TOKEN_PREFIX + refreshToken;
        String userIdStr = redisUtils.get(redisKey);

        if (StrUtil.isBlank(userIdStr)) {
            // refresh_token 已过期/不存在 → 幂等，视为已退出
            log.info("[LOGOUT] refresh_token 已过期或不存在: {}", refreshToken.substring(0, 8));
            return;
        }

        Long userId = Long.valueOf(userIdStr);

        // 2. 删除该 refresh_token
        redisUtils.delete(redisKey);
        redisUtils.sRemove(REFRESH_USER_SET_PREFIX + userId, refreshToken);

        // 3. 销毁该用户所有 Sa-Token 会话（使所有设备的 access_token 立即失效）
        StpUtil.logout(userId);

        log.info("[LOGOUT] 用户 {} 已退出，refresh_token={}, 所有会话已销毁",
                userId, refreshToken.substring(0, 8));
    }

    @Override
    public void cleanAllRefreshTokens(Long userId) {
        String userSetKey = REFRESH_USER_SET_PREFIX + userId;
        Set<Object> oldTokens = redisUtils.sMembers(userSetKey);
        if (oldTokens != null && !oldTokens.isEmpty()) {
            for (Object token : oldTokens) {
                redisUtils.delete(REFRESH_TOKEN_PREFIX + token.toString());
            }
            redisUtils.delete(userSetKey);
            log.info("[TOKEN] 清除用户 {} 的 {} 个旧 refresh_token", userId, oldTokens.size());
        }
    }

    /* ==================== 私有辅助方法 ==================== */

    /**
     * 生成 refresh_token 并存入 Redis（String + Set）
     */
    private String generateAndSaveRefreshToken(Long userId) {
        String refreshToken = UUID.randomUUID().toString().replace("-", "");
        String redisKey = REFRESH_TOKEN_PREFIX + refreshToken;
        redisUtils.set(redisKey, userId.toString(), REFRESH_TOKEN_TIMEOUT, TimeUnit.SECONDS);
        // 加入用户维度的 Set
        String userSetKey = REFRESH_USER_SET_PREFIX + userId;
        redisUtils.sAdd(userSetKey, refreshToken);
        redisUtils.expire(userSetKey, REFRESH_TOKEN_TIMEOUT, TimeUnit.SECONDS);
        return refreshToken;
    }

    /**
     * 组装前端需要的用户信息（脱敏）
     */
    private UserInfo buildUserInfo(SysUser user) {
        if (user == null) {
            return UserInfo.builder().build();
        }
        List<String> roles;
        List<String> permissions;
        try {
            roles = StpUtil.getRoleList();
            permissions = StpUtil.getPermissionList();
        } catch (Exception e) {
            roles = Collections.emptyList();
            permissions = Collections.emptyList();
        }

        return UserInfo.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .email(user.getEmail())
                .phone(user.getPhone())
                .gender(user.getGender())
                .roles(roles != null ? roles : Collections.emptyList())
                .permissions(permissions != null ? permissions : Collections.emptyList())
                .lastLoginTime(user.getLastLoginTime())
                .build();
    }
}
