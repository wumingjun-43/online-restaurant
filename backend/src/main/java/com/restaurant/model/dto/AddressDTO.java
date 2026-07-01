package com.restaurant.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 地址新增/编辑请求DTO
 */
@Data
public class AddressDTO {

    /**
     * 收货人姓名（必填）
     */
    @NotBlank(message = "收货人姓名不能为空")
    private String receiverName;

    /**
     * 收货人电话（必填）
     */
    @NotBlank(message = "收货人电话不能为空")
    private String receiverPhone;

    /**
     * 省（必填）
     */
    @NotBlank(message = "省不能为空")
    private String province;

    /**
     * 市（必填）
     */
    @NotBlank(message = "市不能为空")
    private String city;

    /**
     * 区（必填）
     */
    @NotBlank(message = "区不能为空")
    private String district;

    /**
     * 详细地址（必填）
     */
    @NotBlank(message = "详细地址不能为空")
    private String detailAddress;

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
     * 是否设为默认地址（可选，默认false）
     */
    private Boolean isDefault = false;
}
