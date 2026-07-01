package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.common.response.PageResult;
import com.restaurant.mapper.UserMapper;
import com.restaurant.model.entity.User;
import com.restaurant.model.vo.AdminUserVO;
import com.restaurant.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理后台用户管理服务实现类
 * 负责平台管理员对C端用户的分页查询、状态管理等操作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final UserMapper userMapper;

    /**
     * 获取用户列表（分页）
     * 支持按手机号或昵称关键词模糊搜索，按创建时间倒序排列
     */
    @Override
    public PageResult<AdminUserVO> listUsers(int currentPage, int pageSize, String keyword) {
        Page<User> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        // 如果有关键词，则按手机号或昵称进行模糊匹配
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getPhone, keyword).or().like(User::getNickname, keyword));
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> result = userMapper.selectPage(page, wrapper);

        // 将实体列表转换为VO列表
        List<AdminUserVO> voList = result.getRecords().stream().map(user -> {
            AdminUserVO vo = new AdminUserVO();
            vo.setId(user.getId());
            vo.setPhone(user.getPhone());
            vo.setNickname(user.getNickname());
            vo.setAvatar(user.getAvatar());
            vo.setEmail(user.getEmail());
            vo.setGender(user.getGender());
            vo.setStatus(user.getStatus());
            vo.setPoints(user.getPoints());
            vo.setCreateTime(user.getCreateTime() != null ? user.getCreateTime().toString() : null);
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(result.getTotal(), (int) result.getCurrent(), (int) result.getSize(), voList);
    }

    /**
     * 禁用/启用用户
     * 根据用户ID查询用户，切换其status字段（0=禁用，1=正常）
     */
    @Override
    public void toggleUserStatus(Long userId, boolean enabled) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("切换用户状态失败: 用户不存在, userId={}", userId);
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        user.setStatus(enabled ? 1 : 0);
        userMapper.updateById(user);
        log.info("用户状态已切换: userId={}, nickname={}, enabled={}", userId, user.getNickname(), enabled);
    }
}
