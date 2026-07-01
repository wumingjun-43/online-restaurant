package com.restaurant.model.vo;

import lombok.Data;

/**
 * 骑手视图对象
 */
@Data
public class RiderVO {

    /**
     * 骑手ID
     */
    private Long id;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 评分
     */
    private Double rating;

    /**
     * 累计配送单数
     */
    private Integer totalDelivered;

    /**
     * 当前配送订单ID
     */
    private Long currentOrderId;

    /**
     * 纬度
     */
    private Double latitude;

    /**
     * 经度
     */
    private Double longitude;
}
