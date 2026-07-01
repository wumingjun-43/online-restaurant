package com.restaurant.model.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 骑手订单视图对象
 * 用于配送端展示订单详情，包含商家和用户地址信息
 */
@Data
public class RiderOrderVO {

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 商家地址
     */
    private String merchantAddress;

    /**
     * 商家纬度
     */
    private Double merchantLatitude;

    /**
     * 商家经度
     */
    private Double merchantLongitude;

    /**
     * 收货人姓名
     */
    private String receiverName;

    /**
     * 收货人电话（脱敏）
     */
    private String receiverPhone;

    /**
     * 配送地址
     */
    private String deliveryAddress;

    /**
     * 用户纬度
     */
    private Double userLatitude;

    /**
     * 用户经度
     */
    private Double userLongitude;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 实付金额
     */
    private BigDecimal actualAmount;

    /**
     * 订单备注
     */
    private String remark;

    /**
     * 订单状态：0-待支付 1-待商家确认 2-制作中 3-待取餐 4-配送中 5-已完成 6-已取消
     */
    private Integer orderStatus;

    /**
     * 订单状态文本
     */
    private String orderStatusText;

    /**
     * 创建时间
     */
    private String createTime;
}
