package com.restaurant.model.vo;

import lombok.Data;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.List;

/**
 * 订单视图对象
 */
@Data
public class OrderVO {

    /**
     * 订单ID
     */
    private Long id;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 商家Logo
     */
    private String merchantLogo;

    /**
     * 订单总金额
     */
    private Double totalAmount;

    /**
     * 配送费
     */
    private Double deliveryFee;

    /**
     * 优惠金额
     */
    private Double discountAmount;

    /**
     * 实付金额
     */
    private Double actualAmount;

    /**
     * 支付方式
     */
    private String paymentMethod;

    /**
     * 订单状态（0-待支付，1-已支付待接单，2-商家已接单，3-制作中，4-待配送，5-配送中，6-已送达，7-已完成，8-已取消）
     */
    private Integer orderStatus;

    /**
     * 配送地址
     */
    private String deliveryAddress;

    /**
     * 收货人姓名
     */
    private String receiverName;

    /**
     * 收货人电话
     */
    private String receiverPhone;

    /**
     * 订单项列表
     */
    private List<OrderItemVO> items;

    /**
     * 下单时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 预计送达时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime estimatedDeliveryTime;

    /**
     * 实际送达时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualDeliveryTime;
}
