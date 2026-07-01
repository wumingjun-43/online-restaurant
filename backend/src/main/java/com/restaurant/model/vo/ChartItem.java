package com.restaurant.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图表数据项
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChartItem {
    private String name;
    private Long value;
}
