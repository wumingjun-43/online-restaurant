package com.restaurant.controller;

import com.restaurant.common.response.PageResult;
import com.restaurant.common.response.Result;
import com.restaurant.model.vo.MenuItemVO;
import com.restaurant.service.MenuItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 搜索控制器（用户端）
 * API路径: /api/user/search/**
 */
@Slf4j
@RestController
@RequestMapping("/user/search")
@RequiredArgsConstructor
public class SearchController {

    private final MenuItemService menuItemService;

    /**
     * 搜索菜品（支持按关键词、分类、价格区间筛选）
     * GET /api/user/search
     */
    @GetMapping
    public Result<PageResult<MenuItemVO>> search(
            @RequestParam String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "1") int currentPage,
            @RequestParam(defaultValue = "20") int pageSize) {
        log.debug("搜索菜品: keyword={}, categoryId={}, minPrice={}, maxPrice={}",
                keyword, categoryId, minPrice, maxPrice);
        return Result.success(menuItemService.searchItems(keyword, categoryId, minPrice, maxPrice, currentPage, pageSize));
    }
}
