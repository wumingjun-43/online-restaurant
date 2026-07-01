package com.restaurant.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.mapper.DeliveryAddressMapper;
import com.restaurant.mapper.UserMapper;
import com.restaurant.model.dto.UserLoginDTO;
import com.restaurant.model.dto.UserRegisterDTO;
import com.restaurant.model.dto.UserUpdateDTO;
import com.restaurant.model.entity.DeliveryAddress;
import com.restaurant.model.entity.User;
import com.restaurant.model.vo.AddressVO;
import com.restaurant.model.vo.LoginResponseVO;
import com.restaurant.model.vo.UserInfoVO;
import com.restaurant.security.JwtUtil;
import com.restaurant.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * 用户服务实现类
 * 处理用户注册、登录、信息查询与更新等业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final DeliveryAddressMapper deliveryAddressMapper;

    /**
     * 用户注册
     * 1. 检查手机号是否已注册
     * 2. 密码使用 BCrypt 加密后存储
     * 3. 创建用户记录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(UserRegisterDTO dto) {
        log.info("用户注册请求: phone={}", dto.getPhone());

        // 检查手机号是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, dto.getPhone());
        if (userMapper.selectCount(wrapper) > 0) {
            log.warn("注册失败，手机号已存在: {}", dto.getPhone());
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }

        // 创建用户实体
        User user = new User();
        user.setPhone(dto.getPhone());
        // BCrypt 加密密码（自动加盐）
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : "");
        user.setGender(0);
        user.setEmail("");
        user.setStatus(1);
        user.setPoints(0);

        // 保存到数据库
        int rows = userMapper.insert(user);
        if (rows <= 0) {
            log.error("用户注册失败: phone={}", dto.getPhone());
            throw new BusinessException(ResultCode.USER_REGISTER_FAILED);
        }

        log.info("用户注册成功: userId={}, phone={}", user.getId(), dto.getPhone());
    }

    /**
     * 用户登录
     * 1. 根据手机号查询用户
     * 2. 验证账号状态是否正常
     * 3. 验证密码是否正确
     * 4. 生成 JWT Token
     */
    @Override
    public LoginResponseVO login(UserLoginDTO dto) {
        log.info("用户登录请求: phone={}", dto.getPhone());

        // 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, dto.getPhone());
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            log.warn("登录失败，账号不存在: {}", dto.getPhone());
            throw new BusinessException(ResultCode.ACCOUNT_NOT_FOUND);
        }

        // 检查账号状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            log.warn("登录失败，账号已被禁用: {}", dto.getPhone());
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // 验证密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            log.warn("登录失败，密码错误: phone={}", dto.getPhone());
            throw new BusinessException(ResultCode.PASSWORD_INCORRECT);
        }

        // 生成 JWT Token
        String token = jwtUtil.generateToken(user.getPhone(), user.getId(), "USER");

        // 构建响应
        LoginResponseVO vo = new LoginResponseVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setRole("USER");
        // 计算Token过期时间并正确转换为LocalDateTime
        // JwtUtil中expiration字段为private无getter，此处使用固定24小时作为过期时间
        vo.setExpiresAt(LocalDateTime.now(ZoneId.systemDefault()).plusHours(24));

        log.info("用户登录成功: userId={}, phone={}", user.getId(), dto.getPhone());
        return vo;
    }

    /**
     * 获取用户详情
     * 1. 查询用户基本信息
     * 2. 查询默认地址
     */
    @Override
    public UserInfoVO getUserInfo(Long userId) {
        log.info("获取用户详情: userId={}", userId);

        // 查询用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("用户不存在: userId={}", userId);
            throw new BusinessException(ResultCode.ACCOUNT_NOT_FOUND);
        }

        // 构建用户信息VO
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setPhone(user.getPhone());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setGender(user.getGender());
        vo.setEmail(user.getEmail());
        vo.setPoints(user.getPoints());

        // 查询默认地址
        LambdaQueryWrapper<DeliveryAddress> addrWrapper = new LambdaQueryWrapper<>();
        addrWrapper.eq(DeliveryAddress::getUserId, userId)
                   .eq(DeliveryAddress::getIsDefault, 1)
                   .last("LIMIT 1");
        DeliveryAddress defaultAddr = deliveryAddressMapper.selectOne(addrWrapper);
        if (defaultAddr != null) {
            AddressVO addressVO = new AddressVO();
            addressVO.setId(defaultAddr.getId());
            addressVO.setReceiverName(defaultAddr.getReceiverName());
            addressVO.setReceiverPhone(defaultAddr.getReceiverPhone());
            addressVO.setProvince(defaultAddr.getProvince());
            addressVO.setCity(defaultAddr.getCity());
            addressVO.setDistrict(defaultAddr.getDistrict());
            addressVO.setDetailAddress(defaultAddr.getDetailAddress());
            addressVO.setIsDefault(defaultAddr.getIsDefault() == 1);
            vo.setDefaultAddress(addressVO);
        }

        return vo;
    }

    /**
     * 更新用户信息
     * 1. 查询用户是否存在
     * 2. 更新非空字段
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long userId, UserUpdateDTO dto) {
        log.info("更新用户信息: userId={}", userId);

        // 查询用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("用户不存在，无法更新: userId={}", userId);
            throw new BusinessException(ResultCode.ACCOUNT_NOT_FOUND);
        }

        // 更新字段
        if (dto.getNickname() != null) {
            user.setNickname(dto.getNickname());
        }
        if (dto.getAvatar() != null) {
            user.setAvatar(dto.getAvatar());
        }
        if (dto.getGender() != null) {
            user.setGender(dto.getGender());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }

        // 保存更新
        int rows = userMapper.updateById(user);
        if (rows <= 0) {
            log.error("用户信息更新失败: userId={}", userId);
            throw new BusinessException(ResultCode.USER_PROFILE_UPDATE_FAILED);
        }

        log.info("用户信息更新成功: userId={}", userId);
    }

    /**
     * 修改密码
     * 1. 验证旧密码
     * 2. 使用 BCrypt 加密新密码
     * 3. 更新密码
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        log.info("修改密码: userId={}", userId);

        // 查询用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("用户不存在: userId={}", userId);
            throw new BusinessException(ResultCode.ACCOUNT_NOT_FOUND);
        }

        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            log.warn("旧密码校验失败: userId={}", userId);
            throw new BusinessException(ResultCode.PASSWORD_INCORRECT);
        }

        // 加密新密码并更新
        user.setPassword(BCrypt.hashpw(newPassword));
        int rows = userMapper.updateById(user);
        if (rows <= 0) {
            log.error("密码修改失败: userId={}", userId);
            throw new BusinessException(ResultCode.BUSINESS_ERROR);
        }

        log.info("用户密码修改成功: userId={}", userId);
    }

    /**
     * 发送短信验证码
     * 1. 验证手机号格式
     * 2. 生成随机验证码
     * 3. 调用短信服务发送（此处为占位实现）
     */
    @Override
    public void sendVerificationCode(String phone) {
        // 验证手机号格式
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            log.warn("发送验证码失败，手机号格式不正确: {}", phone);
            throw new BusinessException(ResultCode.INVALID_PARAM);
        }

        // 生成6位随机验证码
        String code = String.valueOf((int) ((Math.random() * 900000) + 100000));

        // TODO: 调用短信服务发送验证码
        log.info("短信验证码已生成并发送至 {}: {}", phone, code);
    }
}
