package com.xx.server.base;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xx.server.common.enums.ResultCode;
import com.xx.server.common.exception.BusinessException;
import com.xx.server.common.model.PageQuery;
import com.xx.server.common.model.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 通用 Controller 基类
 * <p>
 * 提供标准 RESTful CRUD 的辅助方法实现。子类继承此类后：
 * <ul>
 *   <li>自行添加 @GetMapping/@PostMapping/@PutMapping/@DeleteMapping 暴露端点</li>
 *   <li>端点方法内调用 doGetById/doSave/doUpdate/doDelete/doPage 完成业务</li>
 *   <li>如需自定义逻辑，直接重写或自行实现即可</li>
 * </ul>
 * <p>
 * 设计说明: 方法不注册为 HTTP 端点，避免 Java 泛型擦除导致的子类方法冲突
 * （Spring MVC 会将参数类型不同的同名方法视为不同端点，产生 Ambiguous mapping 错误）。
 *
 * @param <S> Service 类型 (必须 extends BaseService<T>)
 * @param <T> 实体类型 (必须 extends BaseEntity)
 * @author Pakes
 * @date 2026/07/14
 */
public abstract class BaseController<S extends BaseService<T>, T extends BaseEntity> {

    /**
     * 由子类注入具体的 Service 实现
     * <p>
     * IntelliJ 会对泛型 S 报 "Could not autowire. No beans of 'S' type found."
     * 这是误报 — 运行时 Spring 会通过子类的泛型实参（如 SysUserService）正确注入。
     * 抑制此检查: SpringJavaInjectionPointsAutowiringInspection
     */
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    protected S baseService;

    /**
     * 根据 ID 查询单条记录 (辅助方法，供子类调用)
     *
     * @param id 主键ID
     * @return 查询到的实体
     */
    protected R<T> doGetById(Long id) {
        T entity = baseService.getById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return R.ok(entity);
    }

    /**
     * 新增记录 (辅助方法，供子类调用)
     *
     * @param entity 实体对象
     * @return 新记录的ID
     */
    protected R<Long> doSave(@Validated @RequestBody T entity) {
        baseService.save(entity);
        return R.ok(entity.getId());
    }

    /**
     * 更新记录 (辅助方法，供子类调用)
     *
     * @param entity 实体对象
     * @return 操作结果
     */
    protected R<Void> doUpdate(@Validated @RequestBody T entity) {
        if (entity.getId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "更新操作必须提供ID");
        }
        boolean updated = baseService.updateById(entity);
        if (!updated) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return R.ok();
    }

    /**
     * 逻辑删除记录 (辅助方法，供子类调用)
     *
     * @param id 主键ID
     * @return 操作结果
     */
    protected R<Void> doDelete(Long id) {
        boolean deleted = baseService.removeById(id);
        if (!deleted) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return R.ok();
    }

    /**
     * 分页查询辅助方法 (供子类调用)
     * <p>
     * 由于子类可能需要自定义分页查询参数（如增加关键字搜索），
     * 此方法不注册为 HTTP 端点，而是作为 protected 辅助方法供子类调用。
     * 子类如需暴露分页接口，应自行添加 @GetMapping("/page") 并调用此方法。
     *
     * @param query 分页参数 (pageNum, pageSize, orderBy, isAsc)
     * @return MyBatis-Plus IPage 分页结果 (含 total/records/pages/current/size)
     */
    protected R<IPage<T>> doPage(@Validated PageQuery query) {
        IPage<T> page = baseService.page(query.buildPage());
        return R.ok(page);
    }
}
