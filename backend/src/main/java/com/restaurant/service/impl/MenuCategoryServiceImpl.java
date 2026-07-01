package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.mapper.MenuCategoryMapper;
import com.restaurant.mapper.MerchantMapper;
import com.restaurant.model.dto.MenuCategoryDTO;
import com.restaurant.model.entity.MenuCategory;
import com.restaurant.model.entity.Merchant;
import com.restaurant.model.vo.MenuCategoryVO;
import com.restaurant.service.MenuCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜品分类服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MenuCategoryServiceImpl implements MenuCategoryService {

    private final MenuCategoryMapper menuCategoryMapper;
    private final MerchantMapper merchantMapper;

    /**
     * 新增分类
     */
    @Override
    public void addCategory(Long merchantId, MenuCategoryDTO dto) {
        // 验证商家是否存在
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException(ResultCode.MERCHANT_NOT_FOUND);
        }

        MenuCategory category = new MenuCategory();
        category.setMerchantId(merchantId);
        category.setName(dto.getName());
        category.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        menuCategoryMapper.insert(category);
        log.info("新增分类成功: merchantId={}, name={}", merchantId, dto.getName());
    }

    /**
     * 更新分类
     */
    @Override
    public void updateCategory(Long categoryId, MenuCategoryDTO dto) {
        MenuCategory category = menuCategoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        category.setName(dto.getName());
        category.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        menuCategoryMapper.updateById(category);
        log.info("更新分类成功: categoryId={}", categoryId);
    }

    /**
     * 删除分类
     */
    @Override
    public void deleteCategory(Long categoryId) {
        menuCategoryMapper.deleteById(categoryId);
        log.info("删除分类成功: categoryId={}", categoryId);
    }

    /**
     * 获取商家的分类列表
     */
    @Override
    public List<MenuCategoryVO> listByMerchant(Long merchantId) {
        LambdaQueryWrapper<MenuCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MenuCategory::getMerchantId, merchantId)
               .orderByAsc(MenuCategory::getSortOrder);
        return menuCategoryMapper.selectList(wrapper).stream().map(cat -> {
            MenuCategoryVO vo = new MenuCategoryVO();
            BeanUtils.copyProperties(cat, vo);
            return vo;
        }).collect(Collectors.toList());
    }
}
