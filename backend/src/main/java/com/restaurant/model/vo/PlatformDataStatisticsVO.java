package com.restaurant.model.vo;

import lombok.Data;
import java.util.List;

/**
 * 平台数据统计VO（管理后台使用）
 */
@Data
public class PlatformDataStatisticsVO {
    /** 总用户数 */
    private Long totalUsers;
    /** 今日新增用户 */
    private Long todayNewUsers;
    /** 总商家数 */
    private Long totalMerchants;
    /** 今日新增商家 */
    private Long todayNewMerchants;
    /** 总骑手数 */
    private Long totalRiders;
    /** 总订单数 */
    private Long totalOrders;
    /** 今日订单数 */
    private Long todayOrders;
    /** 今日收入 */
    private Double todayRevenue;
    /** 总收入 */
    private Double totalRevenue;
    /** 收入趋势（近7天） */
    private List<Double> revenueTrend;
    /** 订单趋势（近7天） */
    private List<Long> orderTrend;
}
