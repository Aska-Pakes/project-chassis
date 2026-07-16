package com.xx.server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置
 * <p>
 * 自定义 RedisTemplate，使用 Fastjson2 序列化 Value，String 序列化 Key。
 * 这样存入 Redis 的对象可以被自动序列化/反序列化，同时 Key 保持可读性。
 * <p>
 * 注意: RedissonClient 由 RedissonConfig 单独配置，
 * 此处仅配置 Spring Data Redis 的 RedisTemplate。
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Configuration
public class RedisConfig {

    /**
     * 创建自定义 RedisTemplate
     * <p>
     * Key 序列化: StringRedisSerializer (便于 Redis CLI 查看)
     * Value 序列化: Fastjson2 (支持对象自动序列化/反序列化)
     * Hash Key/Value 同理。
     *
     * @param factory Redis 连接工厂 (由 Spring Boot 自动注入)
     * @return 配置好的 RedisTemplate
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // 使用 Fastjson2 序列化 Value
        FastJson2JsonRedisSerializer<Object> serializer = new FastJson2JsonRedisSerializer<>(Object.class);

        // Key 和 HashKey 使用 String 序列化 (保持可读性)
        StringRedisSerializer stringSerializer = new StringRedisSerializer();

        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setValueSerializer(serializer);
        template.setHashValueSerializer(serializer);

        template.afterPropertiesSet();
        return template;
    }
}
