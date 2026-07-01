package com.restaurant.service;

import com.restaurant.common.response.PageResult;
import com.restaurant.model.dto.UserLoginDTO;
import com.restaurant.model.dto.UserRegisterDTO;
import com.restaurant.model.dto.UserUpdateDTO;
import com.restaurant.model.vo.LoginResponseVO;
import com.restaurant.model.vo.UserInfoVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户服务接口
 * 处理用户注册、登录、信息查询、信息更新等业务
 */
public interface UserService {

    /**
     * 用户注册
     * @param dto 注册信息
     */
    void register(UserRegisterDTO dto);

    /**
     * 用户登录
     * @param dto 登录信息
     * @return 登录响应（含Token）
     */
    LoginResponseVO login(UserLoginDTO dto);

    /**
     * 获取用户详情
     * @param userId 用户ID
     * @return 用户信息VO
     */
    UserInfoVO getUserInfo(Long userId);

    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param dto 更新信息
     */
    void updateUser(Long userId, UserUpdateDTO dto);

    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 发送短信验证码
     * @param phone 手机号
     */
    void sendVerificationCode(String phone);
}
