package com.restaurant.service;

import com.restaurant.common.response.PageResult;
import com.restaurant.model.vo.AdminUserVO;

/**
 * 管理后台用户管理服务接口
 * 处理平台用户列表查询、禁用/启用等业务
 */
public interface AdminUserService {

    /**
     * 获取用户列表（分页）
     * @param currentPage 当前页码
     * @param pageSize 每页大小
     * @param keyword 搜索关键词
     * @return 分页结果
     */
    PageResult<AdminUserVO> listUsers(int currentPage, int pageSize, String keyword);

    /**
     * 禁用/启用用户
     * @param userId 用户ID
     * @param enabled 是否启用
     */
    void toggleUserStatus(Long userId, boolean enabled);
}
