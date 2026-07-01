package com.restaurant.model.vo;

import lombok.Data;

/**
 * 用户详情视图对象（登录后返回，含默认地址信息）
 */
@Data
public class UserInfoVO {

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
     * 默认地址信息
     */
    private AddressVO defaultAddress;
}
