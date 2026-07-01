package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.common.response.PageResult;
import com.restaurant.mapper.MerchantMapper;
import com.restaurant.mapper.MenuCategoryMapper;
import com.restaurant.mapper.MenuItemMapper;
import com.restaurant.model.dto.MerchantRegisterDTO;
import com.restaurant.model.entity.Merchant;
import com.restaurant.model.entity.MenuCategory;
import com.restaurant.model.entity.MenuItem;
import com.restaurant.model.vo.*;
import com.restaurant.service.MerchantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商家服务实现类
 * 处理商家注册、查询、详情等业务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {

    private final MerchantMapper merchantMapper;
    private final MenuCategoryMapper menuCategoryMapper;
    private final MenuItemMapper menuItemMapper;

    /**
     * 商家注册
     */
    @Override
    public void register(MerchantRegisterDTO dto) {
        // 检查手机号是否已被注册
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getPhone, dto.getPhone());
        if (merchantMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }

        Merchant merchant = new Merchant();
        merchant.setName(dto.getName());
        merchant.setPhone(dto.getPhone());
        merchant.setDescription("");
        merchant.setAddress("");
        merchant.setApprovalStatus(0); // 待审核
        merchant.setBusinessStatus(1); // 默认营业中
        merchantMapper.insert(merchant);
        log.info("商家注册成功: name={}", dto.getName());
    }

    /**
     * 获取商家列表（分页）
     */
    @Override
    public PageResult<MerchantVO> listMerchants(int currentPage, int pageSize, String keyword) {
        Page<Merchant> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(keyword != null && !keyword.isEmpty(), Merchant::getName, keyword)
               .eq(Merchant::getApprovalStatus, 1)
               .orderByDesc(Merchant::getTotalSales);
        Page<Merchant> result = merchantMapper.selectPage(page, wrapper);

        List<MerchantVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(result.getTotal(), (int) result.getCurrent(), (int) result.getSize(), voList);
    }

    /**
     * 获取商家详情（用户端浏览用，含分类和推荐菜品）
     */
    @Override
    public MerchantDetailVO getMerchantDetail(Long merchantId) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null || merchant.getApprovalStatus() != 1) {
            throw new BusinessException(ResultCode.MERCHANT_NOT_FOUND);
        }
        if (merchant.getBusinessStatus() == 0) {
            throw new BusinessException(ResultCode.MERCHANT_CLOSED);
        }

        MerchantDetailVO vo = new MerchantDetailVO();
        vo.setMerchantInfo(convertToVO(merchant));

        // 查询该商家的分类
        List<MenuCategory> categories = menuCategoryMapper.selectList(
                new LambdaQueryWrapper<MenuCategory>().eq(MenuCategory::getMerchantId, merchantId));
        vo.setCategories(categories.stream().map(c -> {
            MenuCategoryVO categoryVO = new MenuCategoryVO();
            BeanUtils.copyProperties(c, categoryVO);
            return categoryVO;
        }).collect(Collectors.toList()));

        // 查询推荐菜品
        List<MenuItem> recommendedItems = menuItemMapper.selectList(
                new LambdaQueryWrapper<MenuItem>()
                        .eq(MenuItem::getMerchantId, merchantId)
                        .eq(MenuItem::getIsRecommended, 1)
                        .eq(MenuItem::getStatus, 1)
                        .last("LIMIT 10"));
        vo.setRecommendedItems(recommendedItems.stream().map(item -> {
            MenuItemVO itemVO = new MenuItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList()));

        return vo;
    }

    /**
     * 获取公开商家列表（用户端首页用）
     */
    @Override
    public List<MerchantVO> listPublicMerchants() {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getApprovalStatus, 1)
               .orderByDesc(Merchant::getTotalSales)
               .last("LIMIT 20");
        return merchantMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 实体转 VO
     */
    private MerchantVO convertToVO(Merchant merchant) {
        MerchantVO vo = new MerchantVO();
        BeanUtils.copyProperties(merchant, vo);
        return vo;
    }
}
