package com.restaurant.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户信息更新请求DTO
 */
@Data
public class UserUpdateDTO {

    /**
     * 昵称（可选，最长50字符）
     */
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;

    /**
     * 头像URL（可选）
     */
    private String avatar;

    /**
     * 性别（可选）
     */
    private Integer gender;

    /**
     * 邮箱（可选，带邮箱格式校验）
     */
    @Email(message = "邮箱格式不正确")
    private String email;
}
