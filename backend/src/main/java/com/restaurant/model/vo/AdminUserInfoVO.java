package com.restaurant.model.vo;

import lombok.Data;

/**
 * 管理后台用户信息VO
 */
@Data
public class AdminUserInfoVO {
    /** 管理员ID */
    private Long id;
    /** 用户名 */
    private String username;
    /** 真实姓名 */
    private String realName;
    /** 手机号码 */
    private String phone;
    /** 头像URL */
    private String avatar;
    /** 角色ID */
    private Long roleId;
    /** 角色名称 */
    private String roleName;
    /** 状态：0-禁用 1-正常 */
    private Integer status;
    /** 最后登录时间 */
    private String lastLoginTime;
    /** 权限列表 */
    private java.util.List<String> permissions;
}
