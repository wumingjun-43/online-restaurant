package com.restaurant.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 菜品视图对象
 */
@Data
public class MenuItemVO {

    /**
     * 菜品ID
     */
    private Long id;

    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 分类ID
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
    private Double price;

    /**
     * 原价
     */
    private Double originalPrice;

    /**
     * 已售数量
     */
    private Long sales;

    /**
     * 评分
     */
    private Double rating;

    /**
     * 标签，逗号分隔
     */
    private String tags;

    /**
     * 是否推荐
     */
    private Boolean isRecommended;

    /**
     * 状态（0-下架，1-上架）
     */
    private Integer status;

    /**
     * 规格列表
     */
    private List<MenuItemSpecVO> specs;
}
