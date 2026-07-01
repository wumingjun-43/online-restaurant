package com.restaurant.controller;

import com.restaurant.common.response.Result;
import com.restaurant.model.dto.LoginRequestDTO;
import com.restaurant.model.vo.AdminLoginVO;
import com.restaurant.model.vo.AdminUserInfoVO;
import com.restaurant.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台认证控制器
 * 管理员登录、获取信息、登出
 * API路径: /api/admin/auth/**
 */
@Slf4j
@RestController
@RequestMapping("/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AuthService authService;

    /**
     * 管理员登录
     * POST /api/admin/auth/login
     */
    @PostMapping("/login")
    public Result<AdminLoginVO> login(@Valid @RequestBody LoginRequestDTO dto) {
        log.info("管理员登录请求: username={}", dto.getUsername());
        return Result.success(authService.login(dto));
    }

    /**
     * 获取当前管理员信息
     * GET /api/admin/auth/info
     */
    @GetMapping("/info")
    public Result<AdminUserInfoVO> getInfo() {
        log.debug("获取管理员信息");
        return Result.success(authService.getAdminInfo());
    }

    /**
     * 管理员登出
     * POST /api/admin/auth/logout
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        log.info("管理员登出");
        authService.logout();
        return Result.success();
    }
}
