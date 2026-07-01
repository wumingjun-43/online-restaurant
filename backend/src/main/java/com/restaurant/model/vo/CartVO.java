package com.restaurant.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 购物车视图对象
 */
@Data
public class CartVO {

    /**
     * 购物车项ID
     */
    private Long id;

    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 商家Logo
     */
    private String merchantLogo;

    /**
     * 菜品ID
     */
    private Long menuItemId;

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

    /**
     * 规格名称列表
     */
    private List<String> specNames;
}
