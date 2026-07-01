package com.restaurant.controller;

import com.restaurant.common.response.PageResult;
import com.restaurant.common.response.Result;
import com.restaurant.model.dto.OrderCreateDTO;
import com.restaurant.model.dto.OrderQueryDTO;
import com.restaurant.model.vo.OrderDetailVO;
import com.restaurant.model.vo.OrderStatusVO;
import com.restaurant.model.vo.OrderVO;
import com.restaurant.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器（用户端）
 * API路径: /api/user/order/**
 */
@Slf4j
@RestController
@RequestMapping("/user/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单
     * POST /api/user/order
     * 返回订单编号
     */
    @PostMapping
    public Result<String> createOrder(@RequestHeader("X-User-Id") Long userId,
                                       @Valid @RequestBody OrderCreateDTO dto) {
        log.info("用户创建订单: userId={}, merchantId={}", userId, dto.getMerchantId());
        return Result.success(orderService.createOrder(userId, dto));
    }

    /**
     * 获取订单列表（分页）
     * GET /api/user/order
     */
    @GetMapping
    public Result<PageResult<OrderVO>> listOrders(@RequestHeader("X-User-Id") Long userId,
                                                   OrderQueryDTO dto) {
        log.debug("获取订单列表: userId={}", userId);
        return Result.success(orderService.listOrders(userId, dto));
    }

    /**
     * 获取订单详情
     * GET /api/user/order/{orderNo}
     */
    @GetMapping("/{orderNo}")
    public Result<OrderDetailVO> getOrderDetail(@PathVariable String orderNo) {
        log.debug("获取订单详情: orderNo={}", orderNo);
        return Result.success(orderService.getOrderDetail(orderNo));
    }

    /**
     * 取消订单
     * PUT /api/user/order/{orderNo}/cancel
     */
    @PutMapping("/{orderNo}/cancel")
    public Result<Void> cancelOrder(@PathVariable String orderNo,
                                     @RequestHeader("X-User-Id") Long userId,
                                     @RequestParam String reason) {
        log.info("用户取消订单: orderNo={}, reason={}", orderNo, reason);
        orderService.cancelOrder(orderNo, userId, reason);
        return Result.success();
    }

    /**
     * 确认收货
     * PUT /api/user/order/{orderNo}/confirm
     */
    @PutMapping("/{orderNo}/confirm")
    public Result<Void> confirmReceipt(@PathVariable String orderNo,
                                        @RequestHeader("X-User-Id") Long userId) {
        log.info("用户确认收货: orderNo={}", orderNo);
        orderService.confirmReceipt(orderNo, userId);
        return Result.success();
    }

    /**
     * 支付订单
     * POST /api/user/order/{orderNo}/pay
     */
    @PostMapping("/{orderNo}/pay")
    public Result<Void> payOrder(@PathVariable String orderNo,
                                  @RequestHeader("X-User-Id") Long userId,
                                  @RequestParam String paymentMethod) {
        log.info("用户支付订单: orderNo={}, paymentMethod={}", orderNo, paymentMethod);
        orderService.payOrder(orderNo, userId, paymentMethod);
        return Result.success();
    }

    /**
     * 查询订单状态（用于订单追踪页面）
     * GET /api/user/order/{orderNo}/status
     */
    @GetMapping("/{orderNo}/status")
    public Result<OrderStatusVO> getOrderStatus(@PathVariable String orderNo) {
        log.debug("查询订单状态: orderNo={}", orderNo);
        return Result.success(orderService.getOrderStatus(orderNo));
    }
}
