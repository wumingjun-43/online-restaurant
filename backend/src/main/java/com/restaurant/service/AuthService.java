package com.restaurant.service;

import com.restaurant.model.dto.LoginRequestDTO;
import com.restaurant.model.vo.AdminLoginVO;
import com.restaurant.model.vo.AdminUserInfoVO;

/**
 * 管理后台认证服务接口
 * 处理管理员登录、登出、信息获取、密码修改等业务
 */
public interface AuthService {

    /**
     * 管理员登录
     * @param dto 登录信息
     * @return 登录响应（含Token）
     */
    AdminLoginVO login(LoginRequestDTO dto);

    /**
     * 获取当前登录管理员信息
     * @return 管理员信息VO
     */
    AdminUserInfoVO getAdminInfo();

    /**
     * 管理员登出
     */
    void logout();

    /**
     * 修改密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void changePassword(String oldPassword, String newPassword);
}
