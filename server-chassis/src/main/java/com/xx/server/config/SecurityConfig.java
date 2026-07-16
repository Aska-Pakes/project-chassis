package com.xx.server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 安全配置 — 提供 BCrypt 密码编码器
 *
 * @author Pakes
 * @date 2026/07/15
 */
@Configuration
public class SecurityConfig {

    /**
     * BCrypt 密码编码器
     * <p>
     * 用于用户密码的加密存储和校验。
     * 注册时: {@code encoder.encode(rawPassword)} → 存入数据库
     * 登录时: {@code encoder.matches(rawPassword, encodedPassword)} → 对比
     */
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
