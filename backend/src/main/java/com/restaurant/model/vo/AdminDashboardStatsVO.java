package com.restaurant.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 管理后台仪表盘统计数据视图对象
 */
@Data
public class AdminDashboardStatsVO {

    /** 总用户数 */
    private Long totalUsers;

    /** 商家数量 */
    private Long totalMerchants;

    /** 今日订单数 */
    private Long todayOrders;

    /** 今日收入 */
    private String todayRevenue;

    /** 近7天订单趋势 */
    private List<Long> orderTrend;

    /** 近7天收入趋势 */
    private List<String> revenueTrend;

    /** 各品类商家占比 */
    private List<ChartItem> merchantDistribution;
}
