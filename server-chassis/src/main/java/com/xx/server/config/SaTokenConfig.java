package com.xx.server.config;

import cn.dev33.satoken.stp.StpInterface;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;
import java.util.List;

/**
 * Sa-Token 权限认证配置
 * <p>
 * 实现 {@link StpInterface} 接口，为 Sa-Token 提供当前用户的权限码列表和角色列表。
 * <p>
 * 需要实现的方法:
 * - getPermissionList: 返回当前登录用户拥有的权限码 (如 "user:add", "user:delete")
 * - getRoleList: 返回当前登录用户拥有的角色标识 (如 "admin", "user")
 * <p>
 * 当前为模板实现 (返回空列表)，实际项目中应:
 * 1. 通过 loginId 查询数据库获取用户的角色列表
 * 2. 通过角色列表查询对应的权限码
 * 3. 将权限码和角色标识缓存到 Redis (减少DB查询)
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Configuration
public class SaTokenConfig implements StpInterface {

    /**
     * 获取用户权限码列表
     * <p>
     * 在每次鉴权时调用 (如 StpUtil.checkPermission("user:add"))，
     * Sa-Token 会先调用此方法获取用户的所有权限码，再判断是否包含目标权限。
     * <p>
     * 生产示例:
     * <pre>{@code
     * Long userId = Long.valueOf(loginId.toString());
     * List<SysRole> roles = roleService.getRolesByUserId(userId);
     * List<String> permissions = permissionService.getPermissionsByRoleIds(roleIds);
     * return permissions;
     * }</pre>
     *
     * @param loginId   登录用户ID
     * @param loginType 登录类型 (如 "login", "admin-login")
     * @return 该用户拥有的所有权限码
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // TODO: 实际项目中从数据库/缓存加载用户权限
        // 示例:
        //   Long userId = Long.valueOf(loginId.toString());
        //   return permissionService.getPermissionCodesByUserId(userId);
        return Collections.emptyList();
    }

    /**
     * 获取用户角色标识列表
     * <p>
     * 在每次鉴权时调用 (如 StpUtil.checkRole("admin"))。
     *
     * @param loginId   登录用户ID
     * @param loginType 登录类型
     * @return 该用户拥有的所有角色标识
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        // TODO: 实际项目中从数据库/缓存加载用户角色
        // 示例:
        //   Long userId = Long.valueOf(loginId.toString());
        //   return roleService.getRoleCodesByUserId(userId);
        return Collections.emptyList();
    }
}
