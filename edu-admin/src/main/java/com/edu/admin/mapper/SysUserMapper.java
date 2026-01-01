package com.edu.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.admin.entity.SysUser;

// 去掉 @Mapper 注解，交给 @MapperScan 处理
public interface SysUserMapper extends BaseMapper<SysUser> {
}