package com.restaurant.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 创建订单请求DTO（核心）
 */
@Data
public class OrderCreateDTO {

    /**
     * 商家ID（必填）
     */
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    /**
     * 收货地址ID（必填）
     */
    @NotNull(message = "收货地址ID不能为空")
    private Long addressId;

    /**
     * 订单备注（可选）
     */
    private String remark;

    /**
     * 支付方式：wechat/alipay/balance（必填）
     */
    @NotBlank(message = "支付方式不能为空")
    private String paymentMethod;

    /**
     * 优惠券ID（可选）
     */
    private Long couponId;

    /**
     * 订单项列表（必填）
     */
    @NotEmpty(message = "订单项不能为空")
    @Valid
    private List<OrderItemDTO> items;
}
