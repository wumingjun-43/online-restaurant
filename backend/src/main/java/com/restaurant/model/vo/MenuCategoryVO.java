package com.restaurant.model.vo;

import lombok.Data;

/**
 * 菜单分类视图对象
 */
@Data
public class MenuCategoryVO {

    /**
     * 分类ID
     */
    private Long id;

    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 排序权重
     */
    private Integer sortOrder;
}
