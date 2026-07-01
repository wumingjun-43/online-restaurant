package com.restaurant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.restaurant.model.entity.Cart;
import org.apache.ibatis.annotations.Mapper;

/**
 * 购物车 Mapper 接口
 * 继承 BaseMapper 后自动获得常用 CRUD 方法，无需编写 SQL
 */
@Mapper
public interface CartMapper extends BaseMapper<Cart> {
}
