package com.restaurant.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜品分类表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("menu_category")
public class MenuCategory extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 所属商家ID
     */
    private Long merchantId;

    /**
     * 分类名称（如：热菜、凉菜、汤品、饮品）
     */
    private String name;

    /**
     * 排序权重（数字越小越靠前）
     */
    private Integer sortOrder;
}