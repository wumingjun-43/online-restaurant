package com.restaurant.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 评价表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("review")
public class Review extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 评价用户ID
     */
    private Long userId;

    /**
     * 被评价商家ID
     */
    private Long merchantId;

    /**
     * 关联订单ID
     */
    private Long orderId;

    /**
     * 关联菜品ID（0表示对商家整体评价）
     */
    private Long menuItemId;

    /**
     * 评分：1-5星
     */
    private Integer rating;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价图片URL，逗号分隔（最多3张）
     */
    private String images;

    /**
     * 商家回复内容
     */
    private String replyContent;

    /**
     * 商家回复时间
     */
    private LocalDateTime replyTime;
}