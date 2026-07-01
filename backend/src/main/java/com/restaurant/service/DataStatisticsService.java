package com.restaurant.service;

import com.restaurant.model.vo.MerchantDataStatisticsVO;
import com.restaurant.model.vo.PlatformDataStatisticsVO;

/**
 * 数据统计服务接口
 * 处理商家端数据统计和平台端数据统计的业务逻辑
 */
public interface DataStatisticsService {

    /**
     * 获取商家统计数据
     * @param merchantId 商家ID
     * @return 商家统计数据VO
     */
    MerchantDataStatisticsVO getMerchantStatistics(Long merchantId);

    /**
     * 获取平台统计数据（管理后台用）
     * @return 平台统计数据VO
     */
    PlatformDataStatisticsVO getPlatformStatistics();
}
