package com.restaurant.service;

import com.restaurant.model.dto.CartAddDTO;
import com.restaurant.model.vo.CartVO;

import java.util.List;

/**
 * 购物车服务接口
 * 处理购物车的增删改查、跨店清理等业务
 */
public interface CartService {

    /**
     * 添加商品到购物车
     * @param userId 用户ID
     * @param dto 添加信息
     */
    void addToCart(Long userId, CartAddDTO dto);

    /**
     * 获取购物车列表
     * @param userId 用户ID
     * @return 购物车项列表
     */
    List<CartVO> getCartList(Long userId);

    /**
     * 更新购物车商品数量
     * @param cartId 购物车项ID
     * @param quantity 数量
     */
    void updateQuantity(Long cartId, int quantity);

    /**
     * 删除购物车项
     * @param cartId 购物车项ID
     */
    void removeFromCart(Long cartId);

    /**
     * 清空购物车
     * @param userId 用户ID
     */
    void clearCart(Long userId);

    /**
     * 清除同商家旧数据（用户切换商家时调用，防止跨店下单）
     * @param userId 用户ID
     * @param merchantId 商家ID
     */
    void clearSameMerchantCart(Long userId, Long merchantId);
}
