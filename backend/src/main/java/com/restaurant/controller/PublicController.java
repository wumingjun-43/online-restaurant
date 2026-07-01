package com.restaurant.controller;

import com.restaurant.common.response.Result;
import com.restaurant.model.vo.DashboardVO;
import com.restaurant.model.vo.MerchantVO;
import com.restaurant.model.vo.MenuItemVO;
import com.restaurant.service.DashboardService;
import com.restaurant.service.MerchantService;
import com.restaurant.service.MenuItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 公开接口控制器
 * 不需要登录即可访问的接口，如首页推荐、商家列表、菜品搜索等
 * API路径: /api/public/**
 */
@Slf4j
@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
public class PublicController {

    private final DashboardService dashboardService;
    private final MerchantService merchantService;
    private final MenuItemService menuItemService;

    /**
     * 获取首页推荐数据（轮播图、热门商家、热门菜品）
     * GET /api/public/dashboard
     */
    @GetMapping("/dashboard")
    public Result<DashboardVO> getDashboard() {
        log.debug("获取首页推荐数据");
        return Result.success(dashboardService.getDashboardData());
    }

    /**
     * 获取商家列表（首页推荐商家）
     * GET /api/public/merchants
     */
    @GetMapping("/merchants")
    public Result<List<MerchantVO>> listMerchants() {
        log.debug("获取公开商家列表");
        return Result.success(merchantService.listPublicMerchants());
    }

    /**
     * 获取推荐菜品
     * GET /api/public/recommended-items
     */
    @GetMapping("/recommended-items")
    public Result<List<MenuItemVO>> getRecommendedItems() {
        log.debug("获取推荐菜品");
        return Result.success(menuItemService.getRecommendedItems());
    }

    /**
     * 获取热门菜品
     * GET /api/public/hot-items
     */
    @GetMapping("/hot-items")
    public Result<List<MenuItemVO>> getHotItems(@RequestParam(defaultValue = "10") int limit) {
        log.debug("获取热门菜品, limit={}", limit);
        return Result.success(menuItemService.getHotItems(limit));
    }
}
