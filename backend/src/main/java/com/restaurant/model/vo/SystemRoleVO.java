package com.restaurant.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 角色视图对象
 */
@Data
public class SystemRoleVO {

    /**
     * 角色ID
     */
    private Long id;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 角色编码
     */
    private String roleCode;

    /**
     * 角色描述
     */
    private String description;

    /**
     * 权限列表
     */
    private List<String> permissions;
}
