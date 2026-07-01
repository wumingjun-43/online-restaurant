package com.restaurant.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 菜品新增/编辑请求DTO
 */
@Data
public class MenuItemDTO {

    /**
     * 商家ID（必填）
     */
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    /**
     * 分类ID（必填）
     */
    @NotNull(message = "分类ID不能为空")
    private Long categoryId;

    /**
     * 菜品名称（必填，最长100字符）
     */
    @NotBlank(message = "菜品名称不能为空")
    @Size(max = 100, message = "菜品名称长度不能超过100个字符")
    private String name;

    /**
     * 菜品描述（可选）
     */
    private String description;

    /**
     * 主图URL（可选）
     */
    private String image;

    /**
     * 多图URL，逗号分隔（可选）
     */
    private String images;

    /**
     * 价格（必填，大于0）
     */
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private Double price;

    /**
     * 原价（可选，需大于price）
     */
    private Double originalPrice;

    /**
     * 库存（可选，-1表示不限制）
     */
    private Integer stock = -1;

    /**
     * 标签，逗号分隔（可选）
     */
    private String tags;

    /**
     * 是否推荐（可选）
     */
    private Boolean isRecommended = false;

    /**
     * 规格列表（可选）
     */
    private List<MenuItemSpecDTO> specs;
}
