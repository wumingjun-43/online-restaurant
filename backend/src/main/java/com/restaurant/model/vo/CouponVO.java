package com.restaurant.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 优惠券视图对象
 */
@Data
public class CouponVO {

    /**
     * 优惠券ID
     */
    private Long id;

    /**
     * 优惠券名称
     */
    private String name;

    /**
     * 类型（1-满减券，2-折扣券，3-代金券）
     */
    private Integer type;

    /**
     * 优惠值（满减的金额或折扣比例）
     */
    private Double discountValue;

    /**
     * 最低消费金额
     */
    private Double minAmount;

    /**
     * 有效期开始
     */
    private LocalDateTime validFrom;

    /**
     * 有效期结束
     */
    private LocalDateTime validTo;
}
