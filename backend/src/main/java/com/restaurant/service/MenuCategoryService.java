package com.restaurant.service;

import com.restaurant.model.dto.MenuCategoryDTO;
import com.restaurant.model.vo.MenuCategoryVO;

import java.util.List;

/**
 * 菜品分类服务接口
 * 处理菜品分类的新增、更新、删除、查询等业务
 */
public interface MenuCategoryService {

    /**
     * 新增分类
     * @param merchantId 商家ID
     * @param dto 分类信息
     */
    void addCategory(Long merchantId, MenuCategoryDTO dto);

    /**
     * 更新分类
     * @param categoryId 分类ID
     * @param dto 分类信息
     */
    void updateCategory(Long categoryId, MenuCategoryDTO dto);

    /**
     * 删除分类
     * @param categoryId 分类ID
     */
    void deleteCategory(Long categoryId);

    /**
     * 获取商家的分类列表
     * @param merchantId 商家ID
     * @return 分类列表
     */
    List<MenuCategoryVO> listByMerchant(Long merchantId);
}
