package com.restaurant.controller;

import com.restaurant.common.response.PageResult;
import com.restaurant.common.response.Result;
import com.restaurant.model.vo.AdminMerchantVO;
import com.restaurant.service.AdminMerchantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理后台商家管理控制器
 * API路径: /api/admin/merchant/**
 */
@Slf4j
@RestController
@RequestMapping("/admin/merchant")
@RequiredArgsConstructor
public class AdminMerchantController {

    private final AdminMerchantService adminMerchantService;

    /**
     * 获取商家列表（分页）
     * GET /api/admin/merchant
     */
    @GetMapping
    public Result<PageResult<AdminMerchantVO>> listMerchants(@RequestParam int currentPage,
                                                                @RequestParam int pageSize,
                                                                @RequestParam(required = false) String keyword) {
        log.debug("管理后台获取商家列表: currentPage={}, pageSize={}, keyword={}",
                currentPage, pageSize, keyword);
        return Result.success(adminMerchantService.listMerchants(currentPage, pageSize, keyword));
    }

    /**
     * 审核商家
     * PUT /api/admin/merchant/{id}/approve
     */
    @PutMapping("/{id}/approve")
    public Result<Void> approveMerchant(@PathVariable Long id,
                                         @RequestParam boolean approved,
                                         @RequestParam(required = false) String reason) {
        log.info("管理后台审核商家: id={}, approved={}, reason={}", id, approved, reason);
        adminMerchantService.approveMerchant(id, approved, reason);
        return Result.success();
    }

    /**
     * 获取待审核商家列表
     * GET /api/admin/merchant/pending
     */
    @GetMapping("/pending")
    public Result<List<AdminMerchantVO>> listPendingMerchants() {
        log.debug("管理后台获取待审核商家列表");
        return Result.success(adminMerchantService.listPendingMerchants());
    }
}
