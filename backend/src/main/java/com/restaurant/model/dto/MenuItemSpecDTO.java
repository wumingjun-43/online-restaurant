package com.restaurant.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 菜品规格请求DTO
 */
@Data
public class MenuItemSpecDTO {

    /**
     * 规格名称（如"大份"，必填）
     */
    @NotBlank(message = "规格名称不能为空")
    private String specName;

    /**
     * 规格值（必填）
     */
    @NotNull(message = "规格值不能为空")
    private String specValue;

    /**
     * 价格调整（可选）
     */
    private Double priceAdjustment;

    /**
     * 库存（可选）
     */
    private Integer stock;
}
