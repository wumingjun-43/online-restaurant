package com.restaurant.controller;

import com.restaurant.common.response.PageResult;
import com.restaurant.common.response.Result;
import com.restaurant.model.vo.AdminUserVO;
import com.restaurant.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台用户管理控制器
 * API路径: /api/admin/user/**
 */
@Slf4j
@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    /**
     * 获取用户列表（分页）
     * GET /api/admin/user
     */
    @GetMapping
    public Result<PageResult<AdminUserVO>> listUsers(@RequestParam int currentPage,
                                                       @RequestParam int pageSize,
                                                       @RequestParam(required = false) String keyword) {
        log.debug("管理后台获取用户列表: currentPage={}, pageSize={}, keyword={}",
                currentPage, pageSize, keyword);
        return Result.success(adminUserService.listUsers(currentPage, pageSize, keyword));
    }

    /**
     * 禁用/启用用户
     * PUT /api/admin/user/{id}/status
     */
    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestParam boolean enabled) {
        log.info("管理后台切换用户状态: id={}, enabled={}", id, enabled);
        adminUserService.toggleUserStatus(id, enabled);
        return Result.success();
    }
}
