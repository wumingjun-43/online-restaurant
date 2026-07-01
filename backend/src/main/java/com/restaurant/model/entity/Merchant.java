package com.restaurant.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商家表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("merchant")
public class Merchant extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 店铺名称
     */
    private String name;

    /**
     * 店铺Logo URL
     */
    private String logo;

    /**
     * 店铺简介
     */
    private String description;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 店铺地址
     */
    private String address;

    /**
     * 纬度（用于地图定位）
     */
    private BigDecimal latitude;

    /**
     * 经度（用于地图定位）
     */
    private BigDecimal longitude;

    /**
     * 配送半径（公里）
     */
    private BigDecimal deliveryRadius;

    /**
     * 配送费
     */
    private BigDecimal deliveryFee;

    /**
     * 起送金额
     */
    private BigDecimal minOrderAmount;

    /**
     * 平均评分
     */
    private BigDecimal averageRating;

    /**
     * 总销量
     */
    private Integer totalSales;

    /**
     * 营业状态：0-打烊 1-营业中
     */
    private Integer businessStatus;

    /**
     * 营业时间开始
     */
    private String businessHoursStart;

    /**
     * 营业时间结束
     */
    private String businessHoursEnd;

    /**
     * 审核状态：0-待审核 1-已通过 2-已拒绝
     */
    private Integer approvalStatus;
}