package com.restaurant.model.vo;

import lombok.Data;

/**
 * 商家信息视图对象
 */
@Data
public class MerchantVO {

    /**
     * 商家ID
     */
    private Long id;

    /**
     * 店铺名称
     */
    private String name;

    /**
     * Logo URL
     */
    private String logo;

    /**
     * 店铺简介
     */
    private String description;

    /**
     * 店铺地址
     */
    private String address;

    /**
     * 平均评分
     */
    private Double averageRating;

    /**
     * 总销量
     */
    private Long totalSales;

    /**
     * 配送半径（公里）
     */
    private Double deliveryRadius;

    /**
     * 配送费
     */
    private Double deliveryFee;

    /**
     * 起送价
     */
    private Double minOrderAmount;

    /**
     * 营业状态（0-休息中，1-营业中，2-打烊）
     */
    private Integer businessStatus;

    /**
     * 营业开始时间
     */
    private String businessHoursStart;

    /**
     * 营业结束时间
     */
    private String businessHoursEnd;
}
