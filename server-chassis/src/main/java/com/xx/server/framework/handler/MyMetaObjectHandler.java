package com.xx.server.framework.handler;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.xx.server.common.constant.Constants;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 字段自动填充处理器
 * <p>
 * 实现 {@link MetaObjectHandler} 接口，在执行 INSERT / UPDATE 操作时自动填充公共字段:
 * <ul>
 *   <li>INSERT: createTime, updateTime, createBy, updateBy</li>
 *   <li>UPDATE: updateTime, updateBy</li>
 * </ul>
 * <p>
 * 填充规则:
 * - 时间字段: 当前时间
 * - 用户字段: 从 Sa-Token 获取当前登录用户ID，若未登录则使用系统用户ID (0)
 * <p>
 * 配合实体类上的 {@code @TableField(fill = FieldFill.INSERT)} 注解使用。
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Slf4j
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * INSERT 时自动填充
     *
     * @param metaObject MyBatis 元对象
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        Long userId = getCurrentUserId();

        // —— 严格模式: 字段为 null 时才填充 (已设置的字段不会被覆盖) ——
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "createBy", Long.class, userId);
        this.strictInsertFill(metaObject, "updateBy", Long.class, userId);

        log.debug("INSERT自动填充: createTime={}, updateTime={}, createBy={}, updateBy={}",
                now, now, userId, userId);
    }

    /**
     * UPDATE 时自动填充
     *
     * @param metaObject MyBatis 元对象
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        Long userId = getCurrentUserId();

        // —— 严格模式: 字段为 null 时才填充 ——
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, now);
        this.strictUpdateFill(metaObject, "updateBy", Long.class, userId);

        log.debug("UPDATE自动填充: updateTime={}, updateBy={}", now, userId);
    }

    /**
     * 获取当前登录用户的ID
     * <p>
     * 从 Sa-Token 获取当前会话的用户ID。
     * 如果是未登录的系统操作（如定时任务、后台初始化），返回 0（系统用户）。
     *
     * @return 用户ID
     */
    private Long getCurrentUserId() {
        try {
            // 尝试从 Sa-Token 获取当前登录用户ID
            if (StpUtil.isLogin()) {
                return StpUtil.getLoginIdAsLong();
            }
        } catch (Exception e) {
            // Sa-Token 未初始化或无会话时忽略异常
            log.trace("无法获取登录用户ID，使用系统用户: {}", e.getMessage());
        }
        // 返回系统用户ID (表示系统自动化操作)
        return Constants.SYSTEM_USER_ID;
    }
}
