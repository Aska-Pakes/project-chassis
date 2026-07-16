package com.xx.server.base;

import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 业务 Service 接口基类
 * <p>
 * 继承 MyBatis-Plus 的 IService，自动获得以下能力：
 * <ul>
 *   <li>save / saveBatch — 新增</li>
 *   <li>removeById / removeBatchByIds — 删除 (逻辑删除)</li>
 *   <li>updateById / updateBatchById — 更新</li>
 *   <li>getById / list / listByIds — 查询</li>
 *   <li>page — 分页查询</li>
 *   <li>count — 计数</li>
 * </ul>
 * <p>
 * 业务模块的 Service 接口只需 extends BaseService<实体> 即可获得全部 CRUD 能力。
 * 如需自定义方法，在子接口中直接声明即可。
 *
 * @param <T> 实体类型，必须继承 BaseEntity
 * @author Pakes
 * @date 2026/07/14
 */
public interface BaseService<T extends BaseEntity> extends IService<T> {

    // IService 已提供完整的通用 CRUD 方法，此处作为扩展点保留。
    // 未来可在此添加所有模块共用的业务方法（如批量逻辑删除、树形查询等）。

    /**
     * 逻辑删除 (与 IService.removeById 语义相同，MyBatis-Plus 自动处理)
     *
     * @param id 主键ID
     * @return 是否删除成功
     */
    @Override
    default boolean removeById(java.io.Serializable id) {
        return IService.super.removeById(id);
    }
}
