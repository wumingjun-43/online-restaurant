package com.restaurant.model.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 日收入明细
 */
@Data
public class DailyIncomeVO {

    /**
     * 日期
     */
    private String date;

    /**
     * 当日收入
     */
    private BigDecimal income;

    /**
     * 当日完成订单数
     */
    private Integer orderCount;
}
