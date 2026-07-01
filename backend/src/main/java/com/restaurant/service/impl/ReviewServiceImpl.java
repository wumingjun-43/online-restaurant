package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.common.response.PageResult;
import com.restaurant.mapper.OrderMapper;
import com.restaurant.mapper.ReviewMapper;
import com.restaurant.model.entity.Order;
import com.restaurant.model.entity.Review;
import com.restaurant.model.vo.ReviewVO;
import com.restaurant.service.ReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 评价服务实现类
 * 负责处理用户评价的提交、商家回复、评价列表查询等核心业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;

    /**
     * 提交评价
     * 校验订单是否存在且属于当前用户、订单状态是否为已完成，检查是否已存在重复评价，
     * 然后创建评价记录并插入数据库
     *
     * @param userId 用户ID
     * @param dto    评价信息DTO
     */
    @Override
    public void submitReview(Long userId, com.restaurant.model.dto.ReviewDTO dto) {
        log.info("用户 {} 提交评价，orderId={}, rating={}", userId, dto.getOrderId(), dto.getRating());

        // 使用 LambdaQueryWrapper 查询订单是否存在
        LambdaQueryWrapper<Order> orderWrapper = Wrappers.lambdaQuery(Order.class);
        orderWrapper.eq(Order::getId, dto.getOrderId());
        Order order = orderMapper.selectOne(orderWrapper);

        if (order == null) {
            log.warn("订单 {} 不存在", dto.getOrderId());
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        // 校验订单是否属于当前用户，防止越权评价
        if (!order.getUserId().equals(userId)) {
            log.warn("订单 {} 不属于用户 {}，评价被拒绝", dto.getOrderId(), userId);
            throw new BusinessException(ResultCode.ACCESS_DENIED, "无权评价该订单");
        }

        // 校验订单状态是否为已完成（状态码5表示已完成）
        if (order.getOrderStatus() != 5) {
            log.warn("订单 {} 状态为 {}，不是已完成状态，不允许评价", dto.getOrderId(), order.getOrderStatus());
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "只有已完成的订单才能评价");
        }

        // 检查该订单是否已经评价过，防止重复评价
        LambdaQueryWrapper<Review> reviewWrapper = Wrappers.lambdaQuery(Review.class);
        reviewWrapper.eq(Review::getOrderId, dto.getOrderId());
        Long count = reviewMapper.selectCount(reviewWrapper);
        if (count > 0) {
            log.warn("订单 {} 已经被评价过，拒绝重复评价", dto.getOrderId());
            throw new BusinessException(ResultCode.DUPLICATE_OPERATION, "该订单已评价过");
        }

        // 创建评价实体并填充字段
        Review review = new Review();
        review.setUserId(userId);
        review.setMerchantId(order.getMerchantId());
        review.setOrderId(dto.getOrderId());
        review.setMenuItemId(dto.getMenuItemId() != null ? dto.getMenuItemId() : 0L);
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        review.setImages(dto.getImages());

        reviewMapper.insert(review);
        log.info("用户 {} 评价提交成功，评价ID={}", userId, review.getId());
    }

    /**
     * 获取商家评价列表（分页）
     * 根据商家ID查询该商家的所有评价，按创建时间降序排列，返回分页结果
     *
     * @param merchantId  商家ID
     * @param currentPage 当前页码
     * @param pageSize    每页大小
     * @return 分页结果
     */
    @Override
    public PageResult<ReviewVO> listReviews(Long merchantId, int currentPage, int pageSize) {
        log.info("查询商家 {} 的评价列表，page={}/{}", merchantId, currentPage, pageSize);

        // 使用 LambdaQueryWrapper 构建分页查询条件
        LambdaQueryWrapper<Review> wrapper = Wrappers.lambdaQuery(Review.class);
        wrapper.eq(Review::getMerchantId, merchantId)
               .orderByDesc(Review::getCreateTime);

        // 执行分页查询
        Page<Review> page = new Page<>(currentPage, pageSize);
        Page<Review> resultPage = reviewMapper.selectPage(page, wrapper);

        // 将 Review 实体列表转换为 ReviewVO 列表
        List<ReviewVO> voList = resultPage.getRecords().stream().map(review -> {
            ReviewVO vo = new ReviewVO();
            BeanUtils.copyProperties(review, vo);
            // 由于 ReviewVO 中有 nickname 和 avatar 字段来自用户表，这里简化处理，
            // 实际项目中可通过 userId 查询用户表填充
            vo.setUserId(review.getUserId());
            return vo;
        }).collect(Collectors.toList());

        PageResult<ReviewVO> pageResult = PageResult.of(
                resultPage.getTotal(),
                currentPage,
                pageSize,
                voList
        );

        log.info("商家 {} 评价列表查询完成，共 {} 条评价", merchantId, pageResult.getTotal());
        return pageResult;
    }

    /**
     * 获取用户评价列表（分页）
     * 根据用户ID查询该用户的所有评价，按创建时间降序排列，返回分页结果
     *
     * @param userId      用户ID
     * @param currentPage 当前页码
     * @param pageSize    每页大小
     * @return 分页结果
     */
    @Override
    public PageResult<ReviewVO> listUserReviews(Long userId, int currentPage, int pageSize) {
        log.info("查询用户 {} 的评价列表，page={}/{}", userId, currentPage, pageSize);

        // 使用 LambdaQueryWrapper 构建分页查询条件
        LambdaQueryWrapper<Review> wrapper = Wrappers.lambdaQuery(Review.class);
        wrapper.eq(Review::getUserId, userId)
               .orderByDesc(Review::getCreateTime);

        // 执行分页查询
        Page<Review> page = new Page<>(currentPage, pageSize);
        Page<Review> resultPage = reviewMapper.selectPage(page, wrapper);

        // 将 Review 实体列表转换为 ReviewVO 列表
        List<ReviewVO> voList = resultPage.getRecords().stream().map(review -> {
            ReviewVO vo = new ReviewVO();
            BeanUtils.copyProperties(review, vo);
            vo.setUserId(review.getUserId());
            return vo;
        }).collect(Collectors.toList());

        PageResult<ReviewVO> pageResult = PageResult.of(
                resultPage.getTotal(),
                currentPage,
                pageSize,
                voList
        );

        log.info("用户 {} 评价列表查询完成，共 {} 条评价", userId, pageResult.getTotal());
        return pageResult;
    }

    /**
     * 商家回复评价
     * 校验评价是否属于该商家，然后更新回复内容和回复时间
     *
     * @param reviewId   评价ID
     * @param merchantId 商家ID
     * @param content    回复内容
     */
    @Override
    public void replyReview(Long reviewId, Long merchantId, String content) {
        log.info("商家 {} 回复评价 {}", merchantId, reviewId);

        // 使用 LambdaQueryWrapper 查询评价是否存在
        LambdaQueryWrapper<Review> wrapper = Wrappers.lambdaQuery(Review.class);
        wrapper.eq(Review::getId, reviewId);
        Review review = reviewMapper.selectOne(wrapper);

        if (review == null) {
            log.warn("评价 {} 不存在", reviewId);
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND, "评价不存在");
        }

        // 校验评价是否属于该商家，防止越权回复
        if (!review.getMerchantId().equals(merchantId)) {
            log.warn("评价 {} 不属于商家 {}，回复被拒绝", reviewId, merchantId);
            throw new BusinessException(ResultCode.ACCESS_DENIED, "无权回复该评价");
        }

        // 更新回复内容和回复时间
        review.setReplyContent(content);
        review.setReplyTime(LocalDateTime.now());
        reviewMapper.updateById(review);

        log.info("商家 {} 成功回复评价 {}", merchantId, reviewId);
    }
}
