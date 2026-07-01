package com.restaurant.controller;

import com.restaurant.common.response.Result;
import com.restaurant.model.vo.FavoriteVO;
import com.restaurant.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收藏控制器（用户端）
 * API路径: /api/user/favorite/**
 */
@Slf4j
@RestController
@RequestMapping("/user/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    /**
     * 添加收藏
     * POST /api/user/favorite
     */
    @PostMapping
    public Result<Void> addFavorite(@RequestHeader("X-User-Id") Long userId,
                                     @RequestParam Long merchantId,
                                     @RequestParam(required = false, defaultValue = "0") Long menuItemId) {
        log.info("用户添加收藏: userId={}, merchantId={}, menuItemId={}", userId, merchantId, menuItemId);
        favoriteService.addFavorite(userId, merchantId, menuItemId);
        return Result.success();
    }

    /**
     * 取消收藏
     * DELETE /api/user/favorite
     */
    @DeleteMapping
    public Result<Void> removeFavorite(@RequestHeader("X-User-Id") Long userId,
                                        @RequestParam Long merchantId,
                                        @RequestParam(required = false, defaultValue = "0") Long menuItemId) {
        log.info("用户取消收藏: userId={}, merchantId={}", userId, merchantId);
        favoriteService.removeFavorite(userId, merchantId, menuItemId);
        return Result.success();
    }

    /**
     * 获取收藏列表
     * GET /api/user/favorite
     */
    @GetMapping
    public Result<List<FavoriteVO>> listFavorites(@RequestHeader("X-User-Id") Long userId) {
        log.debug("获取收藏列表: userId={}", userId);
        return Result.success(favoriteService.listFavorites(userId));
    }

    /**
     * 检查是否已收藏
     * GET /api/user/favorite/check
     */
    @GetMapping("/check")
    public Result<Boolean> checkFavorite(@RequestHeader("X-User-Id") Long userId,
                                          @RequestParam Long merchantId) {
        log.debug("检查收藏状态: userId={}, merchantId={}", userId, merchantId);
        return Result.success(favoriteService.isFavorite(userId, merchantId));
    }
}
