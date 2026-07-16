package com.xx.server.config;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.JSONWriter;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Fastjson2 实现的 Redis 序列化器
 * <p>
 * 用于 {@link RedisTemplate} 的 Value 序列化，将 Java 对象序列化为 JSON 字节数组存入 Redis，
 * 从 Redis 读取时反序列化为目标 Java 对象。
 * <p>
 * 线程安全，所有对象转 JSON 时写入类名信息以支持反序列化。
 *
 * @param <T> 序列化的目标类型
 * @author Pakes
 * @date 2026/07/14
 */
public class FastJson2JsonRedisSerializer<T> implements RedisSerializer<T> {

    /** 默认字符集 */
    public static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    /** 目标类型 */
    private final Class<T> clazz;

    public FastJson2JsonRedisSerializer(Class<T> clazz) {
        this.clazz = clazz;
    }

    /**
     * 序列化: Java 对象 → JSON 字节数组
     *
     * @param t 要序列化的对象
     * @return JSON 字节数组
     * @throws SerializationException 序列化失败
     */
    @Override
    public byte[] serialize(T t) throws SerializationException {
        if (t == null) {
            return new byte[0];
        }
        try {
            // 写入类名信息，反序列化时使用
            return JSON.toJSONString(t,
                    JSONWriter.Feature.WriteClassName,
                    JSONWriter.Feature.FieldBased
            ).getBytes(DEFAULT_CHARSET);
        } catch (Exception e) {
            throw new SerializationException("Fastjson2 serialize failed: " + e.getMessage(), e);
        }
    }

    /**
     * 反序列化: JSON 字节数组 → Java 对象
     *
     * @param bytes JSON 字节数组
     * @return 反序列化后的 Java 对象
     * @throws SerializationException 反序列化失败
     */
    @Override
    public T deserialize(byte[] bytes) throws SerializationException {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            String json = new String(bytes, DEFAULT_CHARSET);
            return JSON.parseObject(json, clazz,
                    JSONReader.Feature.SupportAutoType,
                    JSONReader.Feature.FieldBased
            );
        } catch (Exception e) {
            throw new SerializationException("Fastjson2 deserialize failed: " + e.getMessage(), e);
        }
    }
}
