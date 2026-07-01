package com.restaurant.service;

import com.restaurant.model.vo.FavoriteVO;

import java.util.List;

/**
 * 收藏服务接口
 * 处理商家和菜品的收藏、取消收藏、列表查询等业务
 */
public interface FavoriteService {

    /**
     * 收藏商家或菜品
     * @param userId 用户ID
     * @param merchantId 商家ID
     * @param menuItemId 菜品ID（0表示收藏商家）
     */
    void addFavorite(Long userId, Long merchantId, Long menuItemId);

    /**
     * 取消收藏
     * @param userId 用户ID
     * @param merchantId 商家ID
     * @param menuItemId 菜品ID（0表示收藏商家）
     */
    void removeFavorite(Long userId, Long merchantId, Long menuItemId);

    /**
     * 获取收藏列表
     * @param userId 用户ID
     * @return 收藏列表
     */
    List<FavoriteVO> listFavorites(Long userId);

    /**
     * 检查是否已收藏
     * @param userId 用户ID
     * @param merchantId 商家ID
     * @return 是否已收藏
     */
    boolean isFavorite(Long userId, Long merchantId);
}
