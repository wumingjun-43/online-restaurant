package com.restaurant.controller;

import com.restaurant.common.response.Result;
import com.restaurant.model.dto.MenuCategoryDTO;
import com.restaurant.model.dto.MenuItemDTO;
import com.restaurant.model.vo.MenuCategoryVO;
import com.restaurant.model.vo.MenuWithCategoriesVO;
import com.restaurant.service.MenuCategoryService;
import com.restaurant.service.MenuItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商家管理控制器（商家端后台）
 * 商家登录后的操作：菜品管理、订单处理、数据统计等
 * API路径: /api/merchant/manage/**
 */
@Slf4j
@RestController
@RequestMapping("/merchant/manage")
@RequiredArgsConstructor
public class MerchantManageController {

    private final MenuItemService menuItemService;
    private final MenuCategoryService menuCategoryService;

    // ========== 菜品分类管理 ==========

    /**
     * 新增菜品分类
     * POST /api/merchant/manage/category
     */
    @PostMapping("/category")
    public Result<Void> addCategory(@RequestHeader("X-Merchant-Id") Long merchantId,
                                     @Valid @RequestBody MenuCategoryDTO dto) {
        log.info("商家新增菜品分类: merchantId={}, name={}", merchantId, dto.getName());
        menuCategoryService.addCategory(merchantId, dto);
        return Result.success();
    }

    /**
     * 更新菜品分类
     * PUT /api/merchant/manage/category/{id}
     */
    @PutMapping("/category/{id}")
    public Result<Void> updateCategory(@PathVariable Long id,
                                        @Valid @RequestBody MenuCategoryDTO dto) {
        log.info("商家更新菜品分类: id={}", id);
        menuCategoryService.updateCategory(id, dto);
        return Result.success();
    }

    /**
     * 删除菜品分类
     * DELETE /api/merchant/manage/category/{id}
     */
    @DeleteMapping("/category/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        log.info("商家删除菜品分类: id={}", id);
        menuCategoryService.deleteCategory(id);
        return Result.success();
    }

    /**
     * 获取商家分类列表
     * GET /api/merchant/manage/categories
     */
    @GetMapping("/categories")
    public Result<List<MenuCategoryVO>> listCategories(
            @RequestHeader("X-Merchant-Id") Long merchantId) {
        log.debug("获取商家分类列表: merchantId={}", merchantId);
        return Result.success(menuCategoryService.listByMerchant(merchantId));
    }

    // ========== 菜品管理 ==========

    /**
     * 新增菜品
     * POST /api/merchant/manage/item
     */
    @PostMapping("/item")
    public Result<Void> addMenuItem(@RequestHeader("X-Merchant-Id") Long merchantId,
                                     @Valid @RequestBody MenuItemDTO dto) {
        log.info("商家新增菜品: merchantId={}, name={}", merchantId, dto.getName());
        menuItemService.addMenuItem(merchantId, dto);
        return Result.success();
    }

    /**
     * 更新菜品
     * PUT /api/merchant/manage/item/{id}
     */
    @PutMapping("/item/{id}")
    public Result<Void> updateMenuItem(@PathVariable Long id,
                                        @Valid @RequestBody MenuItemDTO dto) {
        log.info("商家更新菜品: id={}", id);
        menuItemService.updateMenuItem(id, dto);
        return Result.success();
    }

    /**
     * 删除菜品
     * DELETE /api/merchant/manage/item/{id}
     */
    @DeleteMapping("/item/{id}")
    public Result<Void> deleteMenuItem(@PathVariable Long id) {
        log.info("商家删除菜品: id={}", id);
        menuItemService.deleteMenuItem(id);
        return Result.success();
    }

    /**
     * 上下架菜品
     * PUT /api/merchant/manage/item/{id}/status
     */
    @PutMapping("/item/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id,
                                      @RequestParam boolean status) {
        log.info("商家上下架菜品: id={}, status={}", id, status);
        menuItemService.toggleMenuItemStatus(id, status);
        return Result.success();
    }

    /**
     * 获取商家菜品（含分类分组）
     * GET /api/merchant/manage/menu
     */
    @GetMapping("/menu")
    public Result<MenuWithCategoriesVO> getMenu(
            @RequestHeader("X-Merchant-Id") Long merchantId) {
        log.debug("获取商家菜单: merchantId={}", merchantId);
        return Result.success(menuItemService.getMenuWithCategories(merchantId));
    }
}
