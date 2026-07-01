package com.restaurant.controller;

import com.restaurant.common.response.PageResult;
import com.restaurant.common.response.Result;
import com.restaurant.model.dto.ReviewDTO;
import com.restaurant.model.vo.ReviewVO;
import com.restaurant.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 评价控制器（用户端）
 * API路径: /api/user/review/**
 */
@Slf4j
@RestController
@RequestMapping("/user/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    /**
     * 提交评价
     * POST /api/user/review
     */
    @PostMapping
    public Result<Void> submitReview(@RequestHeader("X-User-Id") Long userId,
                                      @Valid @RequestBody ReviewDTO dto) {
        log.info("用户提交评价: userId={}, orderId={}", userId, dto.getOrderId());
        reviewService.submitReview(userId, dto);
        return Result.success();
    }

    /**
     * 获取商家评价列表（分页）
     * GET /api/user/review?merchantId=xxx
     */
    @GetMapping
    public Result<PageResult<ReviewVO>> listReviews(@RequestParam Long merchantId,
                                                      @RequestParam(defaultValue = "1") int currentPage,
                                                      @RequestParam(defaultValue = "10") int pageSize) {
        log.debug("获取商家评价列表: merchantId={}", merchantId);
        return Result.success(reviewService.listReviews(merchantId, currentPage, pageSize));
    }
}
