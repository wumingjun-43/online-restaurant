package com.restaurant.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收藏视图对象
 */
@Data
public class FavoriteVO {

    /**
     * 收藏ID
     */
    private Long id;

    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 商家Logo
     */
    private String merchantLogo;

    /**
     * 平均评分
     */
    private Double averageRating;

    /**
     * 总销量
     */
    private Long totalSales;

    /**
     * 收藏时间
     */
    private LocalDateTime followTime;
}
