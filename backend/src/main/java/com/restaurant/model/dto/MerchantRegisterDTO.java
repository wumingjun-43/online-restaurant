package com.restaurant.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 商家注册请求DTO
 */
@Data
public class MerchantRegisterDTO {

    /**
     * 手机号（必填）
     */
    @NotBlank(message = "手机号不能为空")
    private String phone;

    /**
     * 密码（必填）
     */
    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 商家名称（必填）
     */
    @NotBlank(message = "商家名称不能为空")
    private String name;

    /**
     * 营业执照号（必填）
     */
    @NotBlank(message = "营业执照号不能为空")
    private String licenseNumber;
}
