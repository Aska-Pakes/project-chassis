package com.xx.server.config;

import com.xx.server.config.properties.ThreadPoolProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 异步线程池配置
 * <p>
 * 为 @Async 注解提供自定义的线程池执行器，避免使用 Spring 默认的 SimpleAsyncTaskExecutor
 * （每次新建线程，不限制线程数，有 OOM 风险）。
 * <p>
 * 线程池参数可通过 application.yml 中的 thread-pool.* 配置。
 * 拒绝策略: CallerRunsPolicy (队列满时由调用线程执行，提供背压)
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Configuration
@EnableAsync
@EnableConfigurationProperties(ThreadPoolProperties.class)
public class ThreadPoolConfig {

    /**
     * 异步任务执行器
     * <p>
     * Bean 名称为 "taskExecutor"，@Async 注解默认使用此执行器。
     * 如需多个执行器，可使用 @Async("beanName") 指定。
     *
     * @param props 线程池配置属性
     * @return 配置好的 ThreadPoolTaskExecutor
     */
    @Bean("taskExecutor")
    public ThreadPoolTaskExecutor taskExecutor(ThreadPoolProperties props) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // 核心线程数 (默认: CPU核数)
        executor.setCorePoolSize(props.getCorePoolSize());
        // 最大线程数 (默认: CPU核数*2)
        executor.setMaxPoolSize(props.getMaxPoolSize());
        // 队列容量 (存放等待执行的任务)
        executor.setQueueCapacity(props.getQueueCapacity());
        // 非核心线程空闲存活时间 (秒)
        executor.setKeepAliveSeconds(props.getKeepAliveSeconds());
        // 线程名前缀 (便于日志排查)
        executor.setThreadNamePrefix("async-task-");

        /**
         * 拒绝策略: CallerRunsPolicy
         * 当线程池和队列都满时，由提交任务的线程（即主线程）执行任务。
         * 优点:
         *   - 提供天然的背压 (主线程执行异步任务时会阻塞新请求的提交)
         *   - 不会丢失任务
         * 缺点:
         *   - 可能导致主线程响应变慢
         */
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        // 应用关闭时等待正在执行的任务完成
        executor.setWaitForTasksToCompleteOnShutdown(true);
        // 最大等待时间 (秒)
        executor.setAwaitTerminationSeconds(60);

        executor.initialize();
        return executor;
    }
}
