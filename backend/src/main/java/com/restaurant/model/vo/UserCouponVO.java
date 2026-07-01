package com.restaurant.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户优惠券视图对象
 */
@Data
public class UserCouponVO {

    /**
     * 领取记录ID
     */
    private Long id;

    /**
     * 优惠券名称
     */
    private String couponName;

    /**
     * 类型（1-满减券，2-折扣券，3-代金券）
     */
    private Integer type;

    /**
     * 优惠值
     */
    private Double discountValue;

    /**
     * 最低消费金额
     */
    private Double minAmount;

    /**
     * 状态（0-未使用，1-已使用，2-已过期）
     */
    private Integer status;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;
}
