package com.xx.server.base;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 实体基类 — 所有数据库实体都应继承此类
 * <p>
 * 提供公共字段:
 * <ul>
 *   <li>id — 主键 (自增)</li>
 *   <li>createTime — 创建时间 (自动填充)</li>
 *   <li>updateTime — 更新时间 (自动填充)</li>
 *   <li>createBy — 创建人ID (自动填充)</li>
 *   <li>updateBy — 更新人ID (自动填充)</li>
 *   <li>isDeleted — 逻辑删除标记 (0=正常, 1=已删除, 由 MyBatis-Plus 自动处理)</li>
 *   <li>version — 乐观锁版本号 (每次更新自增)</li>
 * </ul>
 *
 * 注意:
 * - @TableLogic 生效后, MyBatis-Plus 会自动在查询/更新时附加 WHERE is_deleted=0
 * - delete() 操作会被转换为 UPDATE is_deleted=1
 * - @Version 在更新时会检查并自增, 不匹配则抛出 OptimisticLockerException
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Data
@EqualsAndHashCode(callSuper = false)
public abstract class BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 ID (数据库自增策略) */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 创建时间 (INSERT 时由 MyMetaObjectHandler 自动填充) */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /** 更新时间 (INSERT 和 UPDATE 时由 MyMetaObjectHandler 自动填充) */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    /** 创建人ID (INSERT 时自动填充当前登录用户ID) */
    @TableField(fill = FieldFill.INSERT)
    private Long createBy;

    /** 更新人ID (INSERT 和 UPDATE 时自动填充当前登录用户ID) */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateBy;

    /**
     * 逻辑删除标记
     * - 0 = 正常
     * - 1 = 已删除
     * <p>
     * {@code @TableLogic} 注解让 MyBatis-Plus 自动处理：
     * - SELECT 时自动追加 WHERE is_deleted = 0
     * - DELETE 时转换为 UPDATE SET is_deleted = 1
     */
    @TableLogic(value = "0", delval = "1")
    private Integer isDeleted;

    /**
     * 乐观锁版本号
     * <p>
     * {@code @Version} 注解让 MyBatis-Plus 在 UPDATE 时：
     * - 将 version 字段 +1
     * - 在 WHERE 条件中加入 version = 原值
     * - 如果版本号不匹配（被其他事务修改），抛出 OptimisticLockerException
     */
    @Version
    private Integer version;
}
