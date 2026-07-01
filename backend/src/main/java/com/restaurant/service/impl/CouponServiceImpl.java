package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.common.response.PageResult;
import com.restaurant.mapper.CouponMapper;
import com.restaurant.mapper.UserCouponMapper;
import com.restaurant.model.entity.Coupon;
import com.restaurant.model.entity.UserCoupon;
import com.restaurant.model.vo.UserCouponVO;
import com.restaurant.service.CouponService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 优惠券服务实现类
 * 负责处理优惠券的查询、领取、抵扣计算等核心业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    /**
     * 获取用户可用优惠券列表
     * 查询用户状态为未使用的优惠券，关联优惠券表填充名称和优惠信息
     *
     * @param userId 用户ID
     * @return 可用优惠券列表
     */
    @Override
    public List<UserCouponVO> listAvailableCoupons(Long userId) {
        log.info("查询用户 {} 的可用优惠券列表", userId);

        // 使用 LambdaQueryWrapper 查询用户未使用的优惠券记录
        LambdaQueryWrapper<UserCoupon> wrapper = Wrappers.lambdaQuery(UserCoupon.class);
        wrapper.eq(UserCoupon::getUserId, userId)
               .eq(UserCoupon::getStatus, 0)
               .orderByDesc(UserCoupon::getCreateTime);
        List<UserCoupon> userCoupons = userCouponMapper.selectList(wrapper);

        if (userCoupons.isEmpty()) {
            log.info("用户 {} 暂无可用优惠券", userId);
            return List.of();
        }

        // 遍历用户优惠券记录，关联查询优惠券表构建 UserCouponVO
        List<UserCouponVO> result = userCoupons.stream().map(userCoupon -> {
            UserCouponVO vo = new UserCouponVO();
            vo.setId(userCoupon.getId());
            vo.setStatus(userCoupon.getStatus());
            vo.setExpireTime(userCoupon.getExpireTime());

            // 通过优惠券ID查询优惠券详情
            LambdaQueryWrapper<Coupon> couponWrapper = Wrappers.lambdaQuery(Coupon.class);
            couponWrapper.eq(Coupon::getId, userCoupon.getCouponId());
            Coupon coupon = couponMapper.selectOne(couponWrapper);

            if (coupon != null) {
                vo.setCouponName(coupon.getName());
                vo.setType(coupon.getType());
                vo.setDiscountValue(coupon.getDiscountValue() != null ? coupon.getDiscountValue().doubleValue() : null);
                vo.setMinAmount(coupon.getMinAmount() != null ? coupon.getMinAmount().doubleValue() : null);
            }
            return vo;
        }).collect(Collectors.toList());

        log.info("用户 {} 可用优惠券列表查询完成，共 {} 条", userId, result.size());
        return result;
    }

    /**
     * 领取优惠券
     * 校验优惠券是否在有效期内、是否已领完，以及用户是否已经领取过，通过后创建用户优惠券记录
     *
     * @param userId   用户ID
     * @param couponId 优惠券ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void claimCoupon(Long userId, Long couponId) {
        log.info("用户 {} 尝试领取优惠券 {}", userId, couponId);

        // 使用 LambdaQueryWrapper 查询优惠券是否存在
        LambdaQueryWrapper<Coupon> couponWrapper = Wrappers.lambdaQuery(Coupon.class);
        couponWrapper.eq(Coupon::getId, couponId);
        Coupon coupon = couponMapper.selectOne(couponWrapper);

        if (coupon == null) {
            log.warn("优惠券 {} 不存在", couponId);
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        // 校验优惠券是否在有效期内
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getValidFrom() != null && now.isBefore(coupon.getValidFrom())) {
            log.warn("优惠券尚未开始发放，validFrom={}", coupon.getValidFrom());
            throw new BusinessException(ResultCode.INVALID_PARAM, "优惠券尚未开始发放");
        }
        if (coupon.getValidTo() != null && now.isAfter(coupon.getValidTo())) {
            log.warn("优惠券已过期，validTo={}", coupon.getValidTo());
            throw new BusinessException(ResultCode.INVALID_PARAM, "优惠券已过期");
        }

        // 校验优惠券是否已发完（totalCount为0表示不限制）
        if (coupon.getTotalCount() != 0) {
            if (coupon.getIssuedCount() != null && coupon.getIssuedCount() >= coupon.getTotalCount()) {
                log.warn("优惠券 {} 已发完", couponId);
                throw new BusinessException(ResultCode.INVALID_PARAM, "优惠券已发完");
            }
        }

        // 校验用户是否已经领取过该优惠券
        LambdaQueryWrapper<UserCoupon> ucWrapper = Wrappers.lambdaQuery(UserCoupon.class);
        ucWrapper.eq(UserCoupon::getUserId, userId)
                 .eq(UserCoupon::getCouponId, couponId)
                 .in(UserCoupon::getStatus, 0, 2);
        Long count = userCouponMapper.selectCount(ucWrapper);
        if (count > 0) {
            log.warn("用户 {} 已领取过该优惠券", userId);
            throw new BusinessException(ResultCode.DUPLICATE_OPERATION, "您已经领取过该优惠券");
        }

        // 创建用户优惠券记录，设置过期时间为优惠券有效期截止时
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0);
        userCoupon.setExpireTime(coupon.getValidTo());
        userCouponMapper.insert(userCoupon);

        // 更新优惠券已发放数量
        coupon.setIssuedCount(coupon.getIssuedCount() == null ? 1 : coupon.getIssuedCount() + 1);
        couponMapper.updateById(coupon);

        log.info("用户 {} 领取优惠券 {} 成功", userId, couponId);
    }

    /**
     * 使用优惠券计算抵扣金额
     * 校验优惠券属于当前用户且未被使用，根据优惠券类型计算优惠后金额
     * 类型说明：1-满减券，2-折扣券，3-无门槛券
     *
     * @param userId      用户ID
     * @param couponId    优惠券ID
     * @param orderAmount 订单金额
     * @return 抵扣后的金额
     */
    @Override
    public BigDecimal applyCoupon(Long userId, Long couponId, BigDecimal orderAmount) {
        log.info("用户 {} 尝试使用优惠券 {}，订单金额={}", userId, couponId, orderAmount);

        // 使用 LambdaQueryWrapper 查询用户未使用的优惠券记录
        LambdaQueryWrapper<UserCoupon> wrapper = Wrappers.lambdaQuery(UserCoupon.class);
        wrapper.eq(UserCoupon::getUserId, userId)
               .eq(UserCoupon::getCouponId, couponId)
               .eq(UserCoupon::getStatus, 0);
        UserCoupon userCoupon = userCouponMapper.selectOne(wrapper);

        if (userCoupon == null) {
            log.warn("用户 {} 未找到可用的优惠券 {}", userId, couponId);
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND, "优惠券不可用");
        }

        // 查询优惠券详情
        LambdaQueryWrapper<Coupon> couponWrapper = Wrappers.lambdaQuery(Coupon.class);
        couponWrapper.eq(Coupon::getId, couponId);
        Coupon coupon = couponMapper.selectOne(couponWrapper);

        if (coupon == null) {
            log.warn("优惠券 {} 不存在", couponId);
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        // 校验优惠券是否在有效期内
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(userCoupon.getExpireTime())) {
            log.warn("优惠券 {} 已过期", couponId);
            throw new BusinessException(ResultCode.INVALID_PARAM, "优惠券已过期");
        }

        // 根据优惠券类型计算折扣金额
        BigDecimal discountAmount = BigDecimal.ZERO;
        Integer type = coupon.getType();

        if (type == null) {
            log.warn("优惠券类型为空，couponId={}", couponId);
            throw new BusinessException(ResultCode.INVALID_PARAM, "优惠券类型异常");
        }

        switch (type) {
            case 1 -> {
                // 满减券：订单金额达到最低消费金额后减免固定金额
                BigDecimal minAmount = coupon.getMinAmount() != null ? coupon.getMinAmount() : BigDecimal.ZERO;
                if (orderAmount.compareTo(minAmount) < 0) {
                    log.warn("订单金额 {} 未达到满减券最低消费金额 {}", orderAmount, minAmount);
                    throw new BusinessException(ResultCode.INVALID_PARAM, "订单金额未达到最低消费要求");
                }
                discountAmount = coupon.getDiscountValue() != null ? coupon.getDiscountValue() : BigDecimal.ZERO;
            }
            case 2 -> {
                // 折扣券：按折扣率计算（如0.8表示8折，即减去20%）
                BigDecimal discountValue = coupon.getDiscountValue() != null ? coupon.getDiscountValue() : BigDecimal.ONE;
                discountAmount = orderAmount.multiply(BigDecimal.ONE.subtract(discountValue));
            }
            case 3 -> {
                // 无门槛券：直接减免固定金额，不限制最低消费
                discountAmount = coupon.getDiscountValue() != null ? coupon.getDiscountValue() : BigDecimal.ZERO;
            }
            default -> {
                log.warn("未知的优惠券类型：{}", type);
                throw new BusinessException(ResultCode.INVALID_PARAM, "不支持的优惠券类型");
            }
        }

        // 抵扣金额不能超过订单金额
        if (discountAmount.compareTo(orderAmount) > 0) {
            discountAmount = orderAmount;
        }

        BigDecimal finalAmount = orderAmount.subtract(discountAmount).setScale(2, BigDecimal.ROUND_HALF_UP);
        log.info("优惠券抵扣计算完成，原金额={}，抵扣金额={}，最终金额={}", orderAmount, discountAmount, finalAmount);
        return finalAmount;
    }
}
