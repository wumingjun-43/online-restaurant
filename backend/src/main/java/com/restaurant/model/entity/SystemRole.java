package com.restaurant.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色表（RBAC权限管理）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("system_role")
public class SystemRole extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 角色名称（如：超级管理员、商家审核员、客服）
     */
    private String roleName;

    /**
     * 角色编码（如：SUPER_ADMIN、MERCHANT_REVIEWER）
     */
    private String roleCode;

    /**
     * 角色描述
     */
    private String description;

    /**
     * 状态：0-禁用 1-正常
     */
    private Integer status;
}