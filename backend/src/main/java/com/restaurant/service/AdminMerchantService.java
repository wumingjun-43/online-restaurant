package com.restaurant.service;

import com.restaurant.common.response.PageResult;
import com.restaurant.model.vo.AdminMerchantVO;

import java.util.List;

/**
 * 管理后台商家管理服务接口
 * 处理商家列表查询、审核等业务
 */
public interface AdminMerchantService {

    /**
     * 获取商家列表（分页）
     * @param currentPage 当前页码
     * @param pageSize 每页大小
     * @param keyword 搜索关键词
     * @return 分页结果
     */
    PageResult<AdminMerchantVO> listMerchants(int currentPage, int pageSize, String keyword);

    /**
     * 审核商家
     * @param merchantId 商家ID
     * @param approved 是否通过
     * @param reason 审核意见
     */
    void approveMerchant(Long merchantId, boolean approved, String reason);

    /**
     * 获取待审核商家列表
     * @return 待审核商家列表
     */
    List<AdminMerchantVO> listPendingMerchants();
}
