package com.restaurant.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 骑手注册请求DTO
 */
@Data
public class RiderRegistrationDTO {

    /**
     * 真实姓名（必填）
     */
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    /**
     * 手机号（必填）
     */
    @NotBlank(message = "手机号不能为空")
    private String phone;

    /**
     * 身份证号（必填）
     */
    @NotBlank(message = "身份证号不能为空")
    private String idCard;

    @NotBlank(message = "密码")
    private String password;


}
