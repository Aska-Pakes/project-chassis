package com.xx.server.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置
 * <p>
 * 启用功能:
 * - 分页插件 (PaginationInnerInterceptor: 自动拦截分页查询，maxLimit=500)
 * - 乐观锁插件 (OptimisticLockerInnerInterceptor: 配合 @Version 实现乐观锁更新)
 * <p>
 * Mapper 扫描路径: com.xx.server.module.**.mapper (所有业务模块的 Mapper)
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Configuration
@MapperScan("com.xx.server.module.**.mapper")
public class MybatisPlusConfig {

    /**
     * MyBatis-Plus 核心拦截器
     * <p>
     * 添加顺序有讲究: 分页插件应放在最前面，乐观锁其次。
     * 注意: 如果同时使用多租户插件，也应在此注册。
     *
     * @return MybatisPlusInterceptor 实例
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // ---- 1. 分页插件 ----
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.MYSQL);
        // 单页最大记录数 (防止恶意传入 pageSize=999999)
        pagination.setMaxLimit(500L);
        // 页码溢出处理: false=溢出时返回空数据, true=溢出时自动调整为最后一页
        pagination.setOverflow(false);
        interceptor.addInnerInterceptor(pagination);

        // ---- 2. 乐观锁插件 ----
        // 配合实体上的 @Version 注解，UPDATE 时自动检查版本号
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());

        return interceptor;
    }
}
