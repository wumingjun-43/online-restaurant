package com.restaurant.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.mapper.SystemUserMapper;
import com.restaurant.model.dto.LoginRequestDTO;
import com.restaurant.model.entity.SystemUser;
import com.restaurant.model.vo.AdminLoginVO;
import com.restaurant.model.vo.AdminUserInfoVO;
import com.restaurant.security.JwtUtil;
import com.restaurant.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Arrays;
import java.util.List;

/**
 * 管理后台认证服务实现类
 * 处理管理员登录、登出、信息获取等
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SystemUserMapper systemUserMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    /**
     * 管理员登录
     * 根据用户名查询管理员账号，验证密码后生成JWT令牌返回
     */
    @Override
    public AdminLoginVO login(LoginRequestDTO dto) {
        // 根据用户名查询管理员
        LambdaQueryWrapper<SystemUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemUser::getUsername, dto.getUsername());
        SystemUser admin = systemUserMapper.selectOne(wrapper);
        if (admin == null) {
            log.warn("管理员登录失败: 账号不存在, username={}", dto.getUsername());
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        // 检查账号是否被禁用
        if (admin.getStatus() == 0) {
            log.warn("管理员登录失败: 账号已禁用, username={}", dto.getUsername());
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // 使用 Spring Security BCryptPasswordEncoder 验证密码（与数据库存储格式兼容）
        if (!passwordEncoder.matches(dto.getPassword(), admin.getPassword())) {
            log.warn("管理员登录失败: 密码错误, username={}", dto.getUsername());
            throw new BusinessException(ResultCode.PASSWORD_INCORRECT);
        }

        // 生成JWT令牌，角色标记为ADMIN
        String token = jwtUtil.generateToken(admin.getUsername(), admin.getId(), "ADMIN");

        // 构建返回VO
        AdminLoginVO vo = new AdminLoginVO();
        vo.setToken(token);
        vo.setAdminId(admin.getId());
        vo.setUsername(admin.getUsername());
        vo.setRealName(admin.getRealName());
        vo.setAvatar(admin.getAvatar());
        vo.setRoleId(admin.getRoleId());
        vo.setExpiresAt(System.currentTimeMillis() + 86400000L);

        // 更新最后登录时间和IP
        admin.setLastLoginTime(java.time.LocalDateTime.now());
        systemUserMapper.updateById(admin);

        log.info("管理员登录成功: username={}, realName={}", dto.getUsername(), admin.getRealName());
        return vo;
    }

    /**
     * 获取当前登录管理员信息
     * 从 SecurityContext 中获取当前认证的用户ID，查询管理员详细信息返回
     */
    @Override
    public AdminUserInfoVO getAdminInfo() {
        // 从 SecurityContext 获取当前登录的管理员ID
        Long adminId = getCurrentAdminId();
        if (adminId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 查询管理员详细信息
        LambdaQueryWrapper<SystemUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemUser::getId, adminId);
        SystemUser admin = systemUserMapper.selectOne(wrapper);
        if (admin == null) {
            throw new BusinessException(ResultCode.ACCOUNT_NOT_FOUND);
        }

        // 构建返回VO
        AdminUserInfoVO vo = new AdminUserInfoVO();
        vo.setId(admin.getId());
        vo.setUsername(admin.getUsername());
        vo.setRealName(admin.getRealName());
        vo.setPhone(admin.getPhone());
        vo.setAvatar(admin.getAvatar());
        vo.setRoleId(admin.getRoleId());
        vo.setStatus(admin.getStatus());
        vo.setLastLoginTime(admin.getLastLoginTime() != null ? admin.getLastLoginTime().toString() : null);
        vo.setPermissions(Arrays.asList(
                "system:user:list",
                "system:merchant:list",
                "system:order:list",
                "system:config:list"
        ));

        log.debug("获取管理员信息成功: adminId={}", adminId);
        return vo;
    }

    /**
     * 管理员登出
     * 记录登出日志，实际Token失效由前端丢弃或网关侧处理
     */
    @Override
    public void logout() {
        Long adminId = getCurrentAdminId();
        log.info("管理员登出: adminId={}", adminId);
    }

    /**
     * 修改管理员密码
     * 验证旧密码正确后，对新密码进行BCrypt加密并更新
     */
    @Override
    public void changePassword(String oldPassword, String newPassword) {
        // 从 SecurityContext 获取当前管理员ID
        Long adminId = getCurrentAdminId();
        if (adminId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 查询管理员账号
        LambdaQueryWrapper<SystemUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemUser::getId, adminId);
        SystemUser admin = systemUserMapper.selectOne(wrapper);
        if (admin == null) {
            throw new BusinessException(ResultCode.ACCOUNT_NOT_FOUND);
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, admin.getPassword())) {
            log.warn("修改密码失败: 旧密码不正确, adminId={}", adminId);
            throw new BusinessException(ResultCode.PASSWORD_INCORRECT);
        }

        // 对新密码进行BCrypt加密并更新
        String hashedPassword = passwordEncoder.encode(newPassword);
        admin.setPassword(hashedPassword);
        systemUserMapper.updateById(admin);

        log.info("管理员修改密码成功: adminId={}", adminId);
    }

    /**
     * 从 SecurityContext 获取当前管理员ID
     */
    private Long getCurrentAdminId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            Object principal = auth.getPrincipal();
            if (principal instanceof Long l) {
                return l;
            }
            if (principal instanceof Number n) {
                return n.longValue();
            }
        }
        return null;
    }
}
