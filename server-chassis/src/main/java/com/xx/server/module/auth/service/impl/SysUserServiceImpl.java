package com.xx.server.module.auth.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xx.server.common.enums.ResultCode;
import com.xx.server.common.exception.BusinessException;
import com.xx.server.common.util.ServletUtils;
import com.xx.server.module.auth.entity.SysUser;
import com.xx.server.module.auth.mapper.SysUserMapper;
import com.xx.server.module.auth.model.dto.LoginDTO;
import com.xx.server.module.auth.model.dto.RegisterDTO;
import com.xx.server.module.auth.model.vo.AuthResult;
import com.xx.server.module.auth.service.ISysUserService;
import com.xx.server.module.auth.service.ITokenService;
import com.xx.server.module.file.model.vo.FileVO;
import com.xx.server.module.file.service.IAvatarService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户服务实现 — 负责用户业务的纯逻辑
 * <p>
 * Token 管理（签发/刷新/删除/清理）委托给 {@link ITokenService}。
 *
 * @author Pakes
 * @date 2026/07/15
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {

    private final BCryptPasswordEncoder passwordEncoder;
    private final ITokenService tokenService;
    private final IAvatarService avatarService;

    @Override
    public AuthResult login(LoginDTO dto) {
        // 1. 查用户
        SysUser user = getByUsername(dto.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 2. 校验账号状态
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_ACCOUNT_DISABLED);
        }

        // 3. 校验密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }

        // 4. 签发 token（内部会清理旧 token）
        AuthResult result = tokenService.issueTokens(user.getId());

        // 5. 更新最后登录信息
        user.setLastLoginTime(LocalDateTime.now());
        user.setLastLoginIp(ServletUtils.getClientIp(ServletUtils.getRequest()));
        updateById(user);

        log.info("[LOGIN] 用户 {} (id={}) 登录成功", user.getUsername(), user.getId());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthResult register(RegisterDTO dto) {
        // 1. 去空格
        String username = StrUtil.trim(dto.getUsername());
        String password = StrUtil.trim(dto.getPassword());
        String confirmPassword = StrUtil.trim(dto.getConfirmPassword());
        String nickname = StrUtil.trim(dto.getNickname());

        // 2. 二次校验密码一致性
        if (!password.equals(confirmPassword)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "两次输入的密码不一致");
        }

        // 3. 校验用户名唯一（DB 唯一索引兜底）
        SysUser existing = getByUsername(username);
        if (existing != null) {
            throw new BusinessException(ResultCode.USER_ACCOUNT_EXISTS);
        }

        // 4. 创建用户
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setStatus(1);
        user.setLastLoginTime(LocalDateTime.now());
        user.setLastLoginIp(ServletUtils.getClientIp(ServletUtils.getRequest()));
        save(user);

        // 5. 上传默认头像到 MinIO 并写入 avatar URL
        uploadDefaultAvatar(user);

        // 6. 签发 token（注册即登录；失败抛异常会回滚 DB INSERT）
        AuthResult result = tokenService.issueTokens(user.getId());

        log.info("[REGISTER] 新用户注册: username={}, id={}, nickname={}", user.getUsername(), user.getId(), nickname);
        return result;
    }

    /**
     * 上传默认头像 — 从 classpath 读取 default_avatar.jpg，生成多尺寸 WebP 并上传 MinIO
     * <p>
     * 失败不阻塞注册（用户可后续自行上传头像）。
     */
    private void uploadDefaultAvatar(SysUser user) {
        try {
            ClassPathResource resource = new ClassPathResource("static/default_avatar.jpg");
            byte[] avatarBytes = resource.getInputStream().readAllBytes();
            FileVO vo = avatarService.uploadAvatar(user.getId(), avatarBytes, "default_avatar.jpg");
            user.setAvatar(vo.getUrl());
            updateById(user);
            log.info("[REGISTER] 默认头像已设置: userId={}, path={}", user.getId(), vo.getUrl());
        } catch (Exception e) {
            log.error("[REGISTER] 默认头像上传失败，用户仍可正常使用: userId={}, error={}",
                    user.getId(), e.getMessage(), e);
        }
    }

    @Override
    public SysUser getByUsername(String username) {
        if (StrUtil.isBlank(username)) return null;
        return getOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
    }
}
