package com.restaurant.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户登录请求DTO
 */
@Data
public class UserLoginDTO {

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
}
