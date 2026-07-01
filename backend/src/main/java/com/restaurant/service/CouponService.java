package com.restaurant.service;

import com.restaurant.model.vo.UserCouponVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 优惠券服务接口
 * 处理优惠券的领取、查询、抵扣计算等业务
 */
public interface CouponService {

    /**
     * 获取用户可用优惠券列表
     * @param userId 用户ID
     * @return 可用优惠券列表
     */
    List<UserCouponVO> listAvailableCoupons(Long userId);

    /**
     * 领取优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     */
    void claimCoupon(Long userId, Long couponId);

    /**
     * 使用优惠券抵扣（计算优惠后金额）
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @param orderAmount 订单金额
     * @return 抵扣后的金额
     */
    BigDecimal applyCoupon(Long userId, Long couponId, BigDecimal orderAmount);
}
