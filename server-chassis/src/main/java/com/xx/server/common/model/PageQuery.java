package com.xx.server.common.model;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.Set;

/**
 * 分页查询参数基类
 * <p>
 * 所有需要分页查询的 DTO 应继承此类。
 * 使用示例:
 * <pre>{@code
 * public class UserPageQueryDTO extends PageQuery {
 *     private String keyword;
 *     private Integer status;
 * }
 * }</pre>
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Data
public class PageQuery {

    /** 当前页码 (从 1 开始) */
    @Min(value = 1, message = "页码最小为1")
    private Integer pageNum = 1;

    /** 每页条数 */
    @Min(value = 1, message = "每页至少1条")
    @Max(value = 500, message = "每页最多500条")
    private Integer pageSize = 10;

    /** 排序字段 (数据库列名，使用下划线命名) */
    private String orderBy;

    /** 是否升序 (true=升序, false=降序) */
    private Boolean isAsc = true;

    /**
     * 构建 MyBatis-Plus 分页对象
     * <p>
     * 注意: orderBy 字段不会直接拼接到 SQL，需要通过 MyBatis-Plus 的 OrderItem 过滤。
     * 生产环境建议对 allowOrderColumns 做白名单校验防止 SQL 注入。
     *
     * @return MyBatis-Plus Page 对象
     */
    public <T> Page<T> buildPage() {
        return buildPage(null);
    }

    /**
     * 构建 MyBatis-Plus 分页对象 (带排序白名单)
     *
     * @param allowedOrderColumns 允许排序的列名白名单 (null=不过滤, 传入空Set=禁用排序)
     * @return MyBatis-Plus Page 对象
     */
    public <T> Page<T> buildPage(Set<String> allowedOrderColumns) {
        Page<T> page = new Page<>(pageNum, pageSize);

        // 如果指定了排序字段且通过白名单校验
        if (StrUtil.isNotBlank(orderBy)) {
            // 白名单校验：如果传入了白名单，则 orderBy 必须在白名单内
            if (allowedOrderColumns == null || allowedOrderColumns.contains(orderBy)) {
                page.addOrder(new OrderItem().setColumn(orderBy).setAsc(isAsc != null && isAsc));
            }
            // 如果不在白名单内，则忽略排序 (防止 SQL 注入)
        }

        return page;
    }
}
