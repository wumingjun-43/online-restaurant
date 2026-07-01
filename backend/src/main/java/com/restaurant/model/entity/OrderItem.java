package com.restaurant.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 订单明细表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_item")
public class OrderItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 菜品ID
     */
    private Long menuItemId;

    /**
     * 菜品名称（冗余存储，防止菜品被删除后无法查看）
     */
    private String menuItemName;

    /**
     * 菜品图片
     */
    private String image;

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 规格ID列表
     */
    private String specIds;

    /**
     * 备注
     */
    private String remark;
}