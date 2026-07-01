package com.restaurant.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 数据统计视图对象
 */
@Data
public class DataStatisticsVO {

    /**
     * 总收入
     */
    private Double totalRevenue;

    /**
     * 总订单数
     */
    private Long totalOrders;

    /**
     * 总用户数
     */
    private Long totalUsers;

    /**
     * 总商家数
     */
    private Long totalMerchants;

    /**
     * 今日收入
     */
    private Double todayRevenue;

    /**
     * 今日订单数
     */
    private Long todayOrders;

    /**
     * 收入趋势列表
     */
    private List<Double> revenueTrend;

    /**
     * 订单趋势列表
     */
    private List<Long> orderTrend;
}
