package com.restaurant.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 评价请求DTO
 */
@Data
public class ReviewDTO {

    /**
     * 订单ID（必填）
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    /**
     * 评分（必填，1-5分）
     */
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低为1")
    @Max(value = 5, message = "评分最高为5")
    private Integer rating;

    /**
     * 评价内容（可选，最长500字符）
     */
    @Size(max = 500, message = "评价内容长度不能超过500个字符")
    private String content;

    /**
     * 评价图片URL，逗号分隔（可选，最多3张）
     */
    private String images;

    /**
     * 关联菜品ID（可选）
     */
    private Long menuItemId;
}
