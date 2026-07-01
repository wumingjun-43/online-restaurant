package com.restaurant.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 权限/菜单表（RBAC权限管理）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("system_permission")
public class SystemPermission extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 父权限ID（0表示顶级）
     */
    private Long parentId;

    /**
     * 权限名称（如：用户管理、商家管理）
     */
    private String permissionName;

    /**
     * 权限编码（如：user:list、merchant:add）
     */
    private String permissionCode;

    /**
     * 类型：1-菜单 2-按钮 3-接口
     */
    private Integer type;

    /**
     * 路由路径或接口路径
     */
    private String path;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 图标
     */
    private String icon;

    /**
     * 状态：0-禁用 1-正常
     */
    private Integer status;
}