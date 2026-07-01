package com.restaurant.model.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 订单状态追踪VO
 */
@Data
public class OrderStatusVO {
    /** 订单编号 */
    private String orderNo;
    /** 订单状态（0-待支付 1-待确认 2-制作中 3-待取餐 4-配送中 5-已完成 6-已取消） */
    private Integer orderStatus;
    /** 状态描述 */
    private String statusDesc;
    /** 下单时间 */
    private LocalDateTime createTime;
    /** 支付时间 */
    private LocalDateTime paymentTime;
    /** 预计送达时间 */
    private LocalDateTime estimatedDeliveryTime;
    /** 实际送达时间 */
    private LocalDateTime actualDeliveryTime;
    /** 当前节点描述 */
    private String currentNodeDesc;
}
