package com.restaurant.service;

import com.restaurant.common.response.PageResult;
import com.restaurant.model.vo.MerchantDetailVO;
import com.restaurant.model.vo.MerchantVO;

import java.util.List;

/**
 * 商家服务接口
 * 处理商家注册、审核、信息管理等业务
 */
public interface MerchantService {

    /**
     * 商家注册
     * @param dto 注册信息
     */
    void register(com.restaurant.model.dto.MerchantRegisterDTO dto);

    /**
     * 获取商家列表（分页，管理后台用）
     * @param currentPage 当前页码
     * @param pageSize 每页大小
     * @param keyword 搜索关键词
     * @return 分页结果
     */
    PageResult<MerchantVO> listMerchants(int currentPage, int pageSize, String keyword);

    /**
     * 获取商家详情
     * @param merchantId 商家ID
     * @return 商家详情VO
     */
    MerchantDetailVO getMerchantDetail(Long merchantId);

    /**
     * 获取商家列表（用户端浏览用，仅返回已审核通过的商家）
     * @return 商家列表
     */
    List<MerchantVO> listPublicMerchants();
}
