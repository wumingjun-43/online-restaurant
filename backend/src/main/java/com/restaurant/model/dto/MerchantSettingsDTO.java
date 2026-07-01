package com.restaurant.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 商家设置请求DTO
 */
@Data
public class MerchantSettingsDTO {

    /**
     * 店铺名称（必填）
     */
    @NotBlank(message = "店铺名称不能为空")
    private String name;

    /**
     * 店铺简介（可选）
     */
    private String description;

    /**
     * Logo URL（可选）
     */
    private String logo;

    /**
     * 联系电话（可选）
     */
    private String phone;

    /**
     * 地址（必填）
     */
    @NotBlank(message = "地址不能为空")
    private String address;

    /**
     * 纬度（必填）
     */
    @NotNull(message = "纬度不能为空")
    private Double latitude;

    /**
     * 经度（必填）
     */
    @NotNull(message = "经度不能为空")
    private Double longitude;

    /**
     * 配送半径（必填，大于0，单位：公里）
     */
    @NotNull(message = "配送半径不能为空")
    @DecimalMin(value = "0.1", message = "配送半径必须大于0")
    private Double deliveryRadius;

    /**
     * 配送费（必填，大于等于0）
     */
    @NotNull(message = "配送费不能为空")
    @DecimalMin(value = "0.0", message = "配送费不能为负数")
    private Double deliveryFee;

    /**
     * 起送价（必填，大于等于0）
     */
    @NotNull(message = "起送价不能为空")
    @DecimalMin(value = "0.0", message = "起送价不能为负数")
    private Double minOrderAmount;

    /**
     * 营业开始时间（必填，格式HH:mm）
     */
    @NotBlank(message = "营业开始时间不能为空")
    private String businessHoursStart;

    /**
     * 营业结束时间（必填，格式HH:mm）
     */
    @NotBlank(message = "营业结束时间不能为空")
    private String businessHoursEnd;
}
