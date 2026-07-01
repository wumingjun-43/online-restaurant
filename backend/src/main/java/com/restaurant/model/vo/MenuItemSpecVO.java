package com.restaurant.model.vo;

import lombok.Data;

/**
 * 菜品规格视图对象
 */
@Data
public class MenuItemSpecVO {

    /**
     * 规格ID
     */
    private Long id;

    /**
     * 规格名称（如"大份"）
     */
    private String specName;

    /**
     * 规格值
     */
    private String specValue;

    /**
     * 价格调整
     */
    private Double priceAdjustment;

    /**
     * 库存
     */
    private Integer stock;
}
