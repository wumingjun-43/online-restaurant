package com.restaurant.model.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 骑手收入查询请求DTO
 */
@Data
public class RiderIncomeQueryDTO {

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;

    /**
     * 统计周期：daily/weekly/monthly
     */
    private String period;
}
