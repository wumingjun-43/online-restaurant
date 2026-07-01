package com.restaurant.model.vo;

import lombok.Data;
import java.util.List;

/**
 * 菜品分类及菜品列表VO（用户端浏览商家菜单用）
 */
@Data
public class MenuWithCategoriesVO {
    /** 商家信息 */
    private MerchantVO merchant;
    /** 分类及菜品列表 */
    private List<CategoryWithItems> categories;

    @Data
    public static class CategoryWithItems {
        /** 分类ID */
        private Long id;
        /** 分类名称 */
        private String name;
        /** 排序 */
        private Integer sortOrder;
        /** 该分类下的菜品列表 */
        private List<MenuItemVO> items;
    }
}
