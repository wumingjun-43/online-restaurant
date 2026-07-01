package com.restaurant.controller;

import com.restaurant.common.response.Result;
import com.restaurant.model.dto.UserLoginDTO;
import com.restaurant.model.dto.UserRegisterDTO;
import com.restaurant.model.dto.UserUpdateDTO;
import com.restaurant.model.vo.LoginResponseVO;
import com.restaurant.model.vo.UserInfoVO;
import com.restaurant.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端控制器
 * 处理顾客端的登录、注册、个人信息等操作
 * API路径: /api/user/**
 */
@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户注册
     * POST /api/user/register
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody UserRegisterDTO dto) {
        log.info("用户注册请求: phone={}", dto.getPhone());
        userService.register(dto);
        return Result.success();
    }

    /**
     * 用户登录
     * POST /api/user/login
     */
    @PostMapping("/login")
    public Result<LoginResponseVO> login(@Valid @RequestBody UserLoginDTO dto) {
        log.info("用户登录请求: phone={}", dto.getPhone());
        return Result.success(userService.login(dto));
    }

    /**
     * 获取用户信息
     * GET /api/user/info
     */
    @GetMapping("/info")
    public Result<UserInfoVO> getUserInfo(@RequestHeader("X-User-Id") Long userId) {
        log.debug("获取用户信息: userId={}", userId);
        return Result.success(userService.getUserInfo(userId));
    }

    /**
     * 更新用户信息
     * PUT /api/user/update
     */
    @PutMapping("/update")
    public Result<Void> updateUser(@RequestHeader("X-User-Id") Long userId,
                                    @Valid @RequestBody UserUpdateDTO dto) {
        log.info("更新用户信息: userId={}", userId);
        userService.updateUser(userId, dto);
        return Result.success();
    }

    /**
     * 修改密码
     * PUT /api/user/change-password
     */
    @PutMapping("/change-password")
    public Result<Void> changePassword(@RequestHeader("X-User-Id") Long userId,
                                        @RequestParam String oldPassword,
                                        @RequestParam String newPassword) {
        log.info("用户修改密码: userId={}", userId);
        userService.changePassword(userId, oldPassword, newPassword);
        return Result.success();
    }

    /**
     * 发送短信验证码
     * POST /api/user/send-code
     */
    @PostMapping("/send-code")
    public Result<Void> sendVerificationCode(@RequestParam String phone) {
        log.info("发送短信验证码: phone={}", phone);
        userService.sendVerificationCode(phone);
        return Result.success();
    }
}
