package com.restaurant.model.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 管理后台登录响应VO
 */
@Data
public class AdminLoginVO {
    /** JWT令牌 */
    private String token;
    /** 管理员ID */
    private Long adminId;
    /** 管理员用户名 */
    private String username;
    /** 管理员真实姓名 */
    private String realName;
    /** 管理员头像 */
    private String avatar;
    /** 角色ID */
    private Long roleId;
    /** Token过期时间戳 */
    private Long expiresAt;
}
