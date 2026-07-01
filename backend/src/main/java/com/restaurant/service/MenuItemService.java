package com.restaurant.service;

import com.restaurant.common.response.PageResult;
import com.restaurant.model.dto.MenuItemDTO;
import com.restaurant.model.vo.MenuWithCategoriesVO;
import com.restaurant.model.vo.MenuItemVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 菜品服务接口
 * 处理菜品的新增、更新、删除、上下架、查询等业务
 */
public interface MenuItemService {

    /**
     * 新增菜品
     * @param merchantId 商家ID
     * @param dto 菜品信息
     */
    void addMenuItem(Long merchantId, MenuItemDTO dto);

    /**
     * 更新菜品
     * @param menuItemId 菜品ID
     * @param dto 菜品信息
     */
    void updateMenuItem(Long menuItemId, MenuItemDTO dto);

    /**
     * 删除菜品
     * @param menuItemId 菜品ID
     */
    void deleteMenuItem(Long menuItemId);

    /**
     * 上下架菜品
     * @param menuItemId 菜品ID
     * @param status 是否上架
     */
    void toggleMenuItemStatus(Long menuItemId, boolean status);

    /**
     * 获取商家的分类及菜品列表（用户端浏览菜单用）
     * @param merchantId 商家ID
     * @return 分类及菜品VO
     */
    MenuWithCategoriesVO getMenuWithCategories(Long merchantId);

    /**
     * 搜索菜品
     * @param keyword 关键词
     * @param categoryId 分类ID（可选）
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param currentPage 当前页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<MenuItemVO> searchItems(String keyword, Integer categoryId,
                                        BigDecimal minPrice, BigDecimal maxPrice,
                                        Integer currentPage, int pageSize);

    /**
     * 获取推荐菜品
     * @return 推荐菜品列表
     */
    List<MenuItemVO> getRecommendedItems();

    /**
     * 获取热门菜品
     * @param limit 数量限制
     * @return 热门菜品列表
     */
    List<MenuItemVO> getHotItems(int limit);
}
