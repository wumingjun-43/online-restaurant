package com.restaurant.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 订单项DTO
 */
@Data
public class OrderItemDTO {

    /**
     * 菜品ID（必填）
     */
    @NotNull(message = "菜品ID不能为空")
    private Long menuItemId;

    /**
     * 数量（必填，最小1）
     */
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为1")
    private Integer quantity;

    /**
     * 规格ID，逗号分隔（可选）
     */
    private String specIds;

    /**
     * 备注（可选）
     */
    private String remark;
}
