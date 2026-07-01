package com.restaurant.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 菜品表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("menu_item")
public class MenuItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 所属商家ID
     */
    private Long merchantId;

    /**
     * 所属分类ID
     */
    private Long categoryId;

    /**
     * 菜品名称
     */
    private String name;

    /**
     * 菜品描述
     */
    private String description;

    /**
     * 主图URL
     */
    private String image;

    /**
     * 多图URL，逗号分隔
     */
    private String images;

    /**
     * 价格
     */
    private BigDecimal price;

    /**
     * 原价（用于显示折扣）
     */
    private BigDecimal originalPrice;

    /**
     * 月销量
     */
    private Integer sales;

    /**
     * 评分
     */
    private BigDecimal rating;

    /**
     * 库存：-1表示不限
     */
    private Integer stock;

    /**
     * 标签，逗号分隔（如：辣,推荐,新品）
     */
    private String tags;

    /**
     * 是否推荐：0-否 1-是
     */
    private Integer isRecommended;

    /**
     * 状态：0-下架 1-上架
     */
    private Integer status;
}