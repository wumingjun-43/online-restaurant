package com.restaurant.model.vo;

import lombok.Data;

/**
 * 订单明细视图对象
 */
@Data
public class OrderItemVO {

    /**
     * 菜品名称
     */
    private String menuItemName;

    /**
     * 菜品图片
     */
    private String image;

    /**
     * 单价
     */
    private Double price;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 规格ID，逗号分隔
     */
    private String specIds;

    /**
     * 备注
     */
    private String remark;
}
