package com.restaurant.service;

import com.restaurant.common.response.PageResult;
import com.restaurant.model.dto.ReviewDTO;
import com.restaurant.model.vo.ReviewVO;

/**
 * 评价服务接口
 * 处理评价的提交、查询、商家回复等业务
 */
public interface ReviewService {

    /**
     * 提交评价
     * @param userId 用户ID
     * @param dto 评价信息
     */
    void submitReview(Long userId, ReviewDTO dto);

    /**
     * 获取商家评价列表（分页）
     * @param merchantId 商家ID
     * @param currentPage 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<ReviewVO> listReviews(Long merchantId, int currentPage, int pageSize);

    /**
     * 获取用户评价列表（分页）
     * @param userId 用户ID
     * @param currentPage 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<ReviewVO> listUserReviews(Long userId, int currentPage, int pageSize);

    /**
     * 商家回复评价
     * @param reviewId 评价ID
     * @param merchantId 商家ID
     * @param content 回复内容
     */
    void replyReview(Long reviewId, Long merchantId, String content);
}
