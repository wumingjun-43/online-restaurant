package com.restaurant.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 订单查询请求DTO（分页）
 */
@Data
public class OrderQueryDTO {

    /**
     * 当前页码（必填，默认1）
     */
    @NotNull(message = "当前页码不能为空")
    @Min(value = 1, message = "页码必须大于0")
    private Integer currentPage = 1;

    /**
     * 每页大小（必填，默认10）
     */
    @NotNull(message = "每页大小不能为空")
    @Min(value = 1, message = "每页大小必须大于0")
    private Integer pageSize = 10;

    /**
     * 订单状态（可选）
     */
    private Integer orderStatus;

    /**
     * 关键词搜索（可选）
     */
    private String keyword;
}
