package com.xx.server.common.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Redis 操作工具类
 * <p>
 * 封装 Spring Data Redis 的 RedisTemplate，提供常用 Redis 数据类型的安全操作方法。
 * 所有方法均做了 null 安全处理，避免 NPE。
 * <p>
 * 支持的操作类型:
 * <ul>
 *   <li>String (get, set, setIfAbsent, incr, decr)</li>
 *   <li>Hash (hSet, hGet, hDelete, ...)</li>
 *   <li>List (lPush, rPush, lRange, ...)</li>
 *   <li>Set (sAdd, sMembers, sIsMember, ...)</li>
 *   <li>ZSet (zAdd, zRange, zRemoveRange, ...)</li>
 *   <li>通用 (delete, hasKey, expire, getExpire)</li>
 * </ul>
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Component
public class RedisUtils {

    /** Spring Data Redis 模板 */
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /* ==================== 通用操作 ==================== */

    /**
     * 设置过期时间
     * @param key  Redis Key
     * @param timeout 过期时间
     * @param unit  时间单位
     * @return true=成功
     */
    public boolean expire(String key, long timeout, TimeUnit unit) {
        if (timeout <= 0) return false;
        Boolean result = redisTemplate.expire(key, timeout, unit);
        return Boolean.TRUE.equals(result);
    }

    /**
     * 获取过期时间 (秒)
     * @param key Redis Key
     * @return 剩余秒数，-1=永久，-2=不存在
     */
    public long getExpire(String key) {
        Long expire = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        return expire != null ? expire : -2;
    }

    /**
     * 判断 Key 是否存在
     */
    public boolean hasKey(String key) {
        Boolean result = redisTemplate.hasKey(key);
        return Boolean.TRUE.equals(result);
    }

    /**
     * 删除一个或多个 Key
     */
    public boolean delete(String... key) {
        if (key == null || key.length == 0) return false;
        Long deleted = redisTemplate.delete(Arrays.asList(key));
        return deleted != null && deleted > 0;
    }

    /**
     * 删除一批 Key
     */
    public long delete(Collection<String> keys) {
        if (keys == null || keys.isEmpty()) return 0;
        Long deleted = redisTemplate.delete(keys);
        return deleted != null ? deleted : 0;
    }

    /* ==================== String 操作 ==================== */

    /**
     * 设置缓存
     */
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 设置缓存 (带过期时间)
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    /**
     * SETNX: 只在 Key 不存在时设置 (常用于分布式锁/防重复)
     *
     * @return true=设置成功(Key不存在), false=Key已存在
     */
    public boolean setIfAbsent(String key, Object value, long timeout, TimeUnit unit) {
        Boolean result = redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit);
        return Boolean.TRUE.equals(result);
    }

    /**
     * 获取缓存
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        return key == null ? null : (T) redisTemplate.opsForValue().get(key);
    }

    /**
     * 自增 (步长 1)
     * @return 自增后的值
     */
    public long incr(String key) {
        Long result = redisTemplate.opsForValue().increment(key);
        return result != null ? result : 0;
    }

    /**
     * 自减 (步长 1)
     * @return 自减后的值
     */
    public long decr(String key) {
        Long result = redisTemplate.opsForValue().decrement(key);
        return result != null ? result : 0;
    }

    /* ==================== Hash 操作 ==================== */

    public void hSet(String key, String hashKey, Object value) {
        redisTemplate.opsForHash().put(key, hashKey, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T hGet(String key, String hashKey) {
        return (T) redisTemplate.opsForHash().get(key, hashKey);
    }

    public long hDelete(String key, Object... hashKeys) {
        Long deleted = redisTemplate.opsForHash().delete(key, hashKeys);
        return deleted != null ? deleted : 0;
    }

    public boolean hHasKey(String key, String hashKey) {
        return Boolean.TRUE.equals(redisTemplate.opsForHash().hasKey(key, hashKey));
    }

    public Map<Object, Object> hEntries(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    /* ==================== List 操作 ==================== */

    public long lPush(String key, Object value) {
        Long result = redisTemplate.opsForList().leftPush(key, value);
        return result != null ? result : 0;
    }

    public long rPush(String key, Object value) {
        Long result = redisTemplate.opsForList().rightPush(key, value);
        return result != null ? result : 0;
    }

    @SuppressWarnings("unchecked")
    public <T> T lPop(String key) {
        return (T) redisTemplate.opsForList().leftPop(key);
    }

    public List<Object> lRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }

    /* ==================== Set 操作 ==================== */

    public long sAdd(String key, Object... values) {
        Long result = redisTemplate.opsForSet().add(key, values);
        return result != null ? result : 0;
    }

    public Set<Object> sMembers(String key) {
        return redisTemplate.opsForSet().members(key);
    }

    public boolean sIsMember(String key, Object value) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, value));
    }

    /**
     * 移除 Set 中的一个或多个元素
     * @return 实际移除的元素数量
     */
    public long sRemove(String key, Object... values) {
        Long result = redisTemplate.opsForSet().remove(key, (Object[]) values);
        return result != null ? result : 0;
    }

    /* ==================== ZSet 操作 ==================== */

    public boolean zAdd(String key, Object value, double score) {
        return Boolean.TRUE.equals(redisTemplate.opsForZSet().add(key, value, score));
    }

    public Set<Object> zRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().range(key, start, end);
    }

    public long zRemoveRange(String key, long start, long end) {
        Long result = redisTemplate.opsForZSet().removeRange(key, start, end);
        return result != null ? result : 0;
    }
}
