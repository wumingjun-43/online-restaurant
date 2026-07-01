package com.restaurant.model.vo;

import lombok.Data;
import java.util.List;

/**
 * 商家数据统计VO
 */
@Data
public class MerchantDataStatisticsVO {
    /** 今日订单数 */
    private Long todayOrders;
    /** 今日收入 */
    private Double todayRevenue;
    /** 本月订单数 */
    private Long monthOrders;
    /** 本月收入 */
    private Double monthRevenue;
    /** 总订单数 */
    private Long totalOrders;
    /** 总收入 */
    private Double totalRevenue;
    /** 订单趋势列表（近7天） */
    private List<Long> orderTrend;
    /** 收入趋势列表（近7天） */
    private List<Double> revenueTrend;
    /** 热销菜品排行 */
    private List<RankItem> topDishes;

    @Data
    public static class RankItem {
        /** 菜品名称 */
        private String name;
        /** 销量 */
        private Long sales;
    }
}
