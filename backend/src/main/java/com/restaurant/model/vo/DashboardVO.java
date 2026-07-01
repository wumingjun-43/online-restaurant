package com.restaurant.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 首页推荐数据视图对象
 */
@Data
public class DashboardVO {

    /**
     * 轮播图列表
     */
    private List<String> banners;

    /**
     * 热门商家列表
     */
    private List<MerchantVO> popularMerchants;

    /**
     * 热门菜品列表
     */
    private List<MenuItemVO> hotDishes;

    /**
     * 分类列表
     */
    private List<MenuCategoryVO> categories;
}
