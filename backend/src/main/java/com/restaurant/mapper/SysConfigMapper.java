package com.restaurant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.restaurant.model.entity.SysConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统配置 Mapper 接口
 * 继承 BaseMapper 后自动获得常用 CRUD 方法，无需编写 SQL
 */
@Mapper
public interface SysConfigMapper extends BaseMapper<SysConfig> {
}
