package com.restaurant.controller;

import com.restaurant.common.response.Result;
import com.restaurant.model.vo.UserCouponVO;
import com.restaurant.service.CouponService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 优惠券控制器（用户端）
 * API路径: /api/user/coupon/**
 */
@Slf4j
@RestController
@RequestMapping("/user/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    /**
     * 获取可用优惠券列表
     * GET /api/user/coupon
     */
    @GetMapping
    public Result<List<UserCouponVO>> listAvailableCoupons(@RequestHeader("X-User-Id") Long userId) {
        log.debug("获取可用优惠券列表: userId={}", userId);
        return Result.success(couponService.listAvailableCoupons(userId));
    }

    /**
     * 领取优惠券
     * POST /api/user/coupon/claim/{id}
     */
    @PostMapping("/claim/{id}")
    public Result<Void> claimCoupon(@RequestHeader("X-User-Id") Long userId,
                                     @PathVariable Long couponId) {
        log.info("用户领取优惠券: userId={}, couponId={}", userId, couponId);
        couponService.claimCoupon(userId, couponId);
        return Result.success();
    }
}
