package com.xx.server.module.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xx.server.module.auth.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper
 *
 * @author Pakes
 * @date 2026/07/15
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}