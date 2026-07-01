package com.restaurant.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("coupon")
public class Coupon extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 优惠券名称（如：满30减5）
     */
    private String name;

    /**
     * 类型：1-满减券 2-折扣券 3-无门槛券
     */
    private Integer type;

    /**
     * 优惠金额（满减/无门槛）或折扣率（折扣券如0.8表示8折）
     */
    private BigDecimal discountValue;

    /**
     * 最低消费金额（满减券需要）
     */
    private BigDecimal minAmount;

    /**
     * 发放总量（0表示不限）
     */
    private Integer totalCount;

    /**
     * 已发放数量
     */
    private Integer issuedCount;

    /**
     * 有效期开始
     */
    private LocalDateTime validFrom;

    /**
     * 有效期结束
     */
    private LocalDateTime validTo;

    /**
     * 适用商家ID（0表示全场通用）
     */
    private Long merchantId;
}