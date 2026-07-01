package com.restaurant.controller;

import com.restaurant.common.response.Result;
import com.restaurant.model.vo.MerchantDetailVO;
import com.restaurant.service.MerchantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 商家浏览控制器（用户端）
 * 用户端查看商家详情、商家菜品列表等
 * API路径: /api/merchant/**
 */
@Slf4j
@RestController
@RequestMapping("/merchant")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;

    /**
     * 获取商家详情（含菜品分类和推荐菜品）
     * GET /api/merchant/{id}/detail
     */
    @GetMapping("/{id}/detail")
    public Result<MerchantDetailVO> getDetail(@PathVariable Long id) {
        log.debug("获取商家详情: merchantId={}", id);
        return Result.success(merchantService.getMerchantDetail(id));
    }
}
