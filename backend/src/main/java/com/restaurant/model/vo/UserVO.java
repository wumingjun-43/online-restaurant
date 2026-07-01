package com.restaurant.model.vo;

import lombok.Data;

/**
 * 用户信息视图对象（不含密码等敏感信息）
 */
@Data
public class UserVO {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 性别（0-未知，1-男，2-女）
     */
    private Integer gender;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 积分
     */
    private Integer points;

    /**
     * 状态（0-禁用，1-正常）
     */
    private Integer status;
}
