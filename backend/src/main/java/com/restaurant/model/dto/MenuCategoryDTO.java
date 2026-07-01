package com.restaurant.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 菜单分类新增/编辑请求DTO
 */
@Data
public class MenuCategoryDTO {

    /**
     * 商家ID（必填）
     */
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    /**
     * 分类名称（必填，最长50字符）
     */
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称长度不能超过50个字符")
    private String name;

    /**
     * 排序权重（可选，默认0）
     */
    private Integer sortOrder = 0;
}
