package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.mapper.CartMapper;
import com.restaurant.mapper.MenuItemMapper;
import com.restaurant.mapper.MerchantMapper;
import com.restaurant.model.dto.CartAddDTO;
import com.restaurant.model.entity.Cart;
import com.restaurant.model.entity.MenuItem;
import com.restaurant.model.entity.Merchant;
import com.restaurant.model.vo.CartVO;
import com.restaurant.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车服务实现类
 * 处理购物车的增删改查、跨店清理等业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;
    private final MenuItemMapper menuItemMapper;
    private final MerchantMapper merchantMapper;

    /**
     * 添加商品到购物车
     * 1. 先清除同商家的旧购物车数据（防止跨店下单）
     * 2. 检查菜品是否存在且上架
     * 3. 检查购物车中是否已有相同菜品
     * 4. 存在则累加数量，不存在则新增
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addToCart(Long userId, CartAddDTO dto) {
        log.info("添加商品到购物车: userId={}, merchantId={}, menuItemId={}", userId, dto.getMerchantId(), dto.getMenuItemId());

        // 清除同商家的旧数据
        clearSameMerchantCart(userId, dto.getMerchantId());

        // 检查菜品是否存在且上架
        LambdaQueryWrapper<MenuItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(MenuItem::getId, dto.getMenuItemId());
        MenuItem menuItem = menuItemMapper.selectOne(itemWrapper);
        if (menuItem == null) {
            log.warn("添加购物车失败，菜品不存在: menuItemId={}", dto.getMenuItemId());
            throw new BusinessException(ResultCode.MENU_ITEM_NOT_FOUND);
        }
        if (menuItem.getStatus() == 0) {
            log.warn("添加购物车失败，菜品已下架: menuItemId={}", dto.getMenuItemId());
            throw new BusinessException(ResultCode.MENU_ITEM_UPDATE_FAILED);
        }

        // 检查购物车中是否已有相同菜品（相同userId + menuItemId + specIds）
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId)
               .eq(Cart::getMenuItemId, dto.getMenuItemId())
               .eq(Cart::getSpecIds, dto.getSpecIds());
        Cart existing = cartMapper.selectOne(wrapper);

        if (existing != null) {
            // 已存在则累加数量
            existing.setQuantity(existing.getQuantity() + dto.getQuantity());
            cartMapper.updateById(existing);
            log.info("购物车商品数量累加: cartId={}, newQuantity={}", existing.getId(), existing.getQuantity());
        } else {
            // 不存在则新增
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setMerchantId(dto.getMerchantId());
            cart.setMenuItemId(dto.getMenuItemId());
            cart.setSpecIds(dto.getSpecIds());
            cart.setQuantity(dto.getQuantity());
            cart.setRemark(dto.getRemark());
            cartMapper.insert(cart);
            log.info("新增购物车项: cartId={}", cart.getId());
        }
    }

    /**
     * 获取购物车列表
     * 1. 查询用户的所有购物车项
     * 2. 关联查询菜品和商家信息，构建 CartVO
     */
    @Override
    public List<CartVO> getCartList(Long userId) {
        log.info("获取购物车列表: userId={}", userId);

        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        List<Cart> cartList = cartMapper.selectList(wrapper);

        if (cartList.isEmpty()) {
            log.info("购物车为空: userId={}", userId);
            return Collections.emptyList();
        }

        // 构建 CartVO 列表，关联查询菜品和商家信息
        return cartList.stream().map(cart -> {
            CartVO vo = new CartVO();
            vo.setId(cart.getId());
            vo.setMerchantId(cart.getMerchantId());
            vo.setMenuItemId(cart.getMenuItemId());
            vo.setSpecIds(cart.getSpecIds());
            vo.setQuantity(cart.getQuantity());
            vo.setRemark(cart.getRemark());

            // 查询菜品信息
            MenuItem menuItem = menuItemMapper.selectById(cart.getMenuItemId());
            if (menuItem != null) {
                vo.setMenuItemName(menuItem.getName());
                vo.setImage(menuItem.getImage());
                vo.setPrice(menuItem.getPrice().doubleValue());
            }

            // 查询商家信息
            Merchant merchant = merchantMapper.selectById(cart.getMerchantId());
            if (merchant != null) {
                vo.setMerchantName(merchant.getName());
                vo.setMerchantLogo(merchant.getLogo());
            }

            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 更新购物车商品数量
     * 1. 查询购物车项是否存在
     * 2. 数量为0则删除该项，否则更新数量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuantity(Long cartId, int quantity) {
        log.info("更新购物车数量: cartId={}, quantity={}", cartId, quantity);

        if (quantity <= 0) {
            // 数量为0则直接删除该项
            removeFromCart(cartId);
            return;
        }

        Cart cart = cartMapper.selectById(cartId);
        if (cart == null) {
            log.warn("更新购物车数量失败，购物车项不存在: cartId={}", cartId);
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        cart.setQuantity(quantity);
        cartMapper.updateById(cart);
        log.info("购物车数量更新成功: cartId={}, quantity={}", cartId, quantity);
    }

    /**
     * 删除购物车项
     * 根据ID删除指定的购物车项
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFromCart(Long cartId) {
        log.info("删除购物车项: cartId={}", cartId);
        cartMapper.deleteById(cartId);
    }

    /**
     * 清空购物车
     * 根据用户ID删除该用户的所有购物车项
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCart(Long userId) {
        log.info("清空购物车: userId={}", userId);
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        cartMapper.delete(wrapper);
    }

    /**
     * 清除同商家旧数据
     * 用户切换商家时，清除原商家的购物车项，防止跨店下单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearSameMerchantCart(Long userId, Long merchantId) {
        log.info("清除同商家购物车数据: userId={}, merchantId={}", userId, merchantId);
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId)
               .eq(Cart::getMerchantId, merchantId);
        cartMapper.delete(wrapper);
    }
}
