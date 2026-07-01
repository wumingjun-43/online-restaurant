package com.restaurant.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 商家详情视图对象（含菜品分类和推荐菜品列表）
 */
@Data
public class MerchantDetailVO {

    /**
     * 商家基本信息
     */
    private MerchantVO merchantInfo;

    /**
     * 菜品分类列表
     */
    private List<MenuCategoryVO> categories;

    /**
     * 推荐菜品列表
     */
    private List<MenuItemVO> recommendedItems;
}
