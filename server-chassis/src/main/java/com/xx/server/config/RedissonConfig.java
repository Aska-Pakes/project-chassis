package com.xx.server.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * Redisson 分布式框架配置
 * <p>
 * Redisson 是基于 Redis 的 Java 驻内存数据网格，提供:
 * - 分布式锁 (RLock)
 * - 限流器 (RRateLimiter)
 * - 分布式集合 (Map, Set, List, Queue, ...)
 * - 分布式原子类 (AtomicLong, CountDownLatch, Semaphore)
 * - 分布式对象 (Bucket, Topic, ...)
 * <p>
 * 当前实现为单机模式。生产环境建议扩展为集群/哨兵配置，
 * 可根据 spring.profiles.active 判断当前环境选择不同配置。
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Configuration
public class RedissonConfig {

    @Value("${spring.data.redis.host:127.0.0.1}")
    private String host;

    @Value("${spring.data.redis.port:6379}")
    private int port;

    @Value("${spring.data.redis.password:}")
    private String password;

    @Value("${spring.data.redis.database:0}")
    private int database;

    /**
     * 创建 RedissonClient 实例
     * <p>
     * destroyMethod="shutdown" 确保应用关闭时释放所有 Redisson 资源。
     * 连接池配置:
     * - connectionPoolSize: 连接池最大连接数
     * - connectionMinimumIdleSize: 最小空闲连接数
     * - idleConnectionTimeout: 空闲连接超时 (ms)
     * - connectTimeout: 连接超时 (ms)
     * - timeout: 命令响应超时 (ms)
     * - retryAttempts/retryInterval: 命令失败重试策略
     *
     * @return RedissonClient 实例
     */
    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient() {
        Config config = new Config();
        String address = "redis://" + host + ":" + port;

        // ---- 单机模式 ----
        config.useSingleServer()
                .setAddress(address)
                .setPassword(StringUtils.hasText(password) ? password : null)
                .setDatabase(database)
                // 连接池: 最大64个连接
                .setConnectionPoolSize(64)
                // 连接池: 最少保持24个空闲连接
                .setConnectionMinimumIdleSize(24)
                // 空闲连接最大存活时间 (10秒)
                .setIdleConnectionTimeout(10000)
                // 连接超时 (3秒)
                .setConnectTimeout(3000)
                // 命令执行超时 (3秒)
                .setTimeout(3000)
                // 命令失败重试次数
                .setRetryAttempts(3)
                // 重试间隔 (1.5秒)
                .setRetryInterval(1500);

        // TODO: 生产环境应扩展以下模式:
        // ---- 集群模式 ----
        // config.useClusterServers()
        //       .addNodeAddress("redis://node1:6379", "redis://node2:6379", "redis://node3:6379")
        //       .setPassword(password);
        //
        // ---- 哨兵模式 ----
        // config.useSentinelServers()
        //       .addSentinelAddress("redis://sentinel1:26379", "redis://sentinel2:26379")
        //       .setMasterName("mymaster")
        //       .setPassword(password);

        return Redisson.create(config);
    }
}
