package com.xx.server.common.util;

import org.redisson.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redisson 分布式工具类
 * <p>
 * 封装 RedissonClient，提供分布式场景的便捷方法：
 * - 分布式锁 (tryLock / unlock)
 * - 限流器 (getRateLimiter)
 * - 原子类 (AtomicLong)
 * - 分布式集合 (Map, Set 等)
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Component
public class RedissonUtils {

    @Autowired
    private RedissonClient redissonClient;

    /* ==================== 分布式锁 ==================== */

    /**
     * 获取分布式锁 (非阻塞)
     * <p>注意: 获取后需要在 finally 中调用 unlock() 释放。
     *
     * @param key 锁的key
     * @return RLock 实例 (通过 lock.tryLock() 尝试获取)
     */
    public RLock getLock(String key) {
        return redissonClient.getLock(key);
    }

    /**
     * 尝试获取分布式锁 (带等待时间和自动释放时间)
     *
     * @param key      锁的key
     * @param waitTime 最大等待时间
     * @param leaseTime 锁持有时间 (超时自动释放，-1=Watchdog续期)
     * @param unit     时间单位
     * @return true=获取成功
     */
    public boolean tryLock(String key, long waitTime, long leaseTime, TimeUnit unit) {
        RLock lock = redissonClient.getLock(key);
        try {
            if (leaseTime > 0) {
                return lock.tryLock(waitTime, leaseTime, unit);
            } else {
                return lock.tryLock(waitTime, unit);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 释放锁
     */
    public void unlock(RLock lock) {
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }

    /* ==================== 限流器 ==================== */

    /**
     * 获取或创建限流器
     *
     * @param key          限流器key
     * @param rate         许可数
     * @param rateInterval 时间间隔
     * @param intervalUnit 时间单位
     * @return RRateLimiter 实例
     */
    public RRateLimiter getRateLimiter(String key, long rate, long rateInterval, RateIntervalUnit intervalUnit) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(key);
        rateLimiter.trySetRate(RateType.OVERALL, rate, rateInterval, intervalUnit);
        return rateLimiter;
    }

    /* ==================== 原子类 ==================== */

    /** 获取分布式 AtomicLong */
    public RAtomicLong getAtomicLong(String key) {
        return redissonClient.getAtomicLong(key);
    }

    /* ==================== 分布式集合缓存 ==================== */

    /** 获取分布式 Map */
    public <K, V> RMap<K, V> getMap(String key) {
        return redissonClient.getMap(key);
    }

    /** 获取分布式 Set */
    public <V> RSet<V> getSet(String key) {
        return redissonClient.getSet(key);
    }
}
