package com.restaurant.model.vo;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 管理后台用户列表VO
 */
@Data
public class AdminUserVO {
    /** 用户ID */
    private Long id;
    /** 手机号 */
    private String phone;
    /** 昵称 */
    private String nickname;
    /** 邮箱 */
    private String email;
    /** 头像URL */
    private String avatar;
    /** 性别（0-未知 1-男 2-女） */
    private Integer gender;
    /** 积分 */
    private Integer points;
    /** 状态：0-禁用 1-正常 */
    private Integer status;
    /** 注册时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createTime;
}
