package com.restaurant.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 菜品规格表（支持多规格如大小份、辣度等）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("menu_item_spec")
public class MenuItemSpec extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 所属菜品ID
     */
    private Long menuItemId;

    /**
     * 规格名称（如：大份/中份/小份 或 辣度）
     */
    private String specName;

    /**
     * 规格值（如：大份、中份、小份 或 微辣、中辣、特辣）
     */
    private String specValue;

    /**
     * 价格调整（相对于基础价格的差价）
     */
    private BigDecimal priceAdjustment;

    /**
     * 库存：-1表示不限
     */
    private Integer stock;

    /**
     * 排序
     */
    private Integer sortOrder;
}