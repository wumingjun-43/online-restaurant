package com.restaurant.controller;

import com.restaurant.common.response.PageResult;
import com.restaurant.common.response.Result;
import com.restaurant.model.vo.OrderDetailVO;
import com.restaurant.model.vo.OrderVO;
import com.restaurant.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台订单管理控制器
 * API路径: /api/admin/order/**
 */
@Slf4j
@RestController
@RequestMapping("/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    /**
     * 获取订单列表（分页，管理后台视角，不按用户ID过滤）
     * GET /api/admin/order
     */
    @GetMapping
    public Result<PageResult<OrderVO>> listOrders(
            @RequestParam int currentPage,
            @RequestParam int pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer orderStatus) {
        log.debug("管理后台获取订单列表: currentPage={}, pageSize={}, orderNo={}, orderStatus={}",
                currentPage, pageSize, orderNo, orderStatus);
        return Result.success(orderService.listAdminOrders(currentPage, pageSize, orderNo, orderStatus));
    }

    /**
     * 获取订单详情
     * GET /api/admin/order/{orderNo}
     */
    @GetMapping("/{orderNo}")
    public Result<OrderDetailVO> getOrderDetail(@PathVariable String orderNo) {
        log.debug("管理后台获取订单详情: orderNo={}", orderNo);
        return Result.success(orderService.getOrderDetail(orderNo));
    }
}
