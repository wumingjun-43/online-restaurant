package com.restaurant.controller;

import com.restaurant.common.response.Result;
import com.restaurant.model.dto.CartAddDTO;
import com.restaurant.model.vo.CartVO;
import com.restaurant.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车控制器（用户端）
 * API路径: /api/user/cart/**
 */
@Slf4j
@RestController
@RequestMapping("/user/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 添加商品到购物车
     * POST /api/user/cart
     */
    @PostMapping
    public Result<Void> addToCart(@RequestHeader("X-User-Id") Long userId,
                                   @Valid @RequestBody CartAddDTO dto) {
        log.info("添加商品到购物车: userId={}, itemId={}", userId, dto.getMenuItemId());
        cartService.addToCart(userId, dto);
        return Result.success();
    }

    /**
     * 获取购物车列表
     * GET /api/user/cart
     */
    @GetMapping
    public Result<List<CartVO>> listCart(@RequestHeader("X-User-Id") Long userId) {
        log.debug("获取购物车列表: userId={}", userId);
        return Result.success(cartService.getCartList(userId));
    }

    /**
     * 更新购物车数量
     * PUT /api/user/cart/{id}
     */
    @PutMapping("/{id}")
    public Result<Void> updateQuantity(@PathVariable Long id,
                                        @RequestParam int quantity) {
        log.info("更新购物车数量: cartId={}, quantity={}", id, quantity);
        cartService.updateQuantity(id, quantity);
        return Result.success();
    }

    /**
     * 删除购物车项
     * DELETE /api/user/cart/{id}
     */
    @DeleteMapping("/{id}")
    public Result<Void> removeFromCart(@PathVariable Long id) {
        log.info("删除购物车项: cartId={}", id);
        cartService.removeFromCart(id);
        return Result.success();
    }

    /**
     * 清空购物车
     * DELETE /api/user/cart/clear
     */
    @DeleteMapping("/clear")
    public Result<Void> clearCart(@RequestHeader("X-User-Id") Long userId) {
        log.info("清空购物车: userId={}", userId);
        cartService.clearCart(userId);
        return Result.success();
    }
}
