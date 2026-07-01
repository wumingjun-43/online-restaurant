package com.restaurant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.restaurant.model.entity.MenuItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜品 Mapper 接口
 * 继承 BaseMapper 后自动获得常用 CRUD 方法，无需编写 SQL
 */
@Mapper
public interface MenuItemMapper extends BaseMapper<MenuItem> {
}
