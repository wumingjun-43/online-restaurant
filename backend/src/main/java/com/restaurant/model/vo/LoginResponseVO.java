package com.restaurant.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 登录响应视图对象
 */
@Data
public class LoginResponseVO {

    /**
     * JWT令牌
     */
    private String token;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 角色（user/merchant/rider/admin）
     */
    private String role;

    /**
     * Token过期时间
     */
    private LocalDateTime expiresAt;
}
