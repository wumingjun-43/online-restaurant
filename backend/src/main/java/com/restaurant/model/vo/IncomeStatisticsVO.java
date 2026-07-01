package com.restaurant.model.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 骑手收入统计视图对象
 */
@Data
public class IncomeStatisticsVO {

    /**
     * 总收入
     */
    private BigDecimal totalIncome;

    /**
     * 总完成订单数
     */
    private Integer totalOrders;

    /**
     * 统计周期：daily/weekly/monthly
     */
    private String period;

    /**
     * 每日收入明细
     */
    private List<DailyIncomeVO> dailyBreakdown;
}
