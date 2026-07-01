package com.restaurant.controller;

import com.restaurant.common.response.Result;
import com.restaurant.model.dto.RiderIncomeQueryDTO;
import com.restaurant.model.dto.RiderLocationDTO;
import com.restaurant.model.dto.RiderLoginDTO;
import com.restaurant.model.vo.IncomeStatisticsVO;
import com.restaurant.model.vo.LoginResponseVO;
import com.restaurant.model.vo.RiderOrderVO;
import com.restaurant.security.JwtUtil;
import com.restaurant.service.RiderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 配送端控制器
 * 处理骑手注册、登录、接单、配送、位置更新等接口
 * API路径: /api/delivery/**
 */
@Slf4j
@RestController
@RequestMapping("/delivery")
@RequiredArgsConstructor
public class DeliveryController {

    private final RiderService riderService;
    private final JwtUtil jwtUtil;

    /**
     * 骑手注册
     * POST /api/delivery/register
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody com.restaurant.model.dto.RiderRegistrationDTO dto) {
        log.info("骑手注册请求: phone={}", dto.getPhone());
        riderService.register(dto);
        return Result.success();
    }

    /**
     * 骑手登录
     * POST /api/delivery/login
     */
    @PostMapping("/login")
    public Result<LoginResponseVO> login(@Valid @RequestBody RiderLoginDTO dto) {
        log.info("骑手登录请求: phone={}", dto.getPhone());
        return Result.success(riderService.riderLogin(dto));
    }

    /**
     * 获取待配送订单列表
     * GET /api/delivery/orders/pending
     */
    @GetMapping("/orders/pending")
    public Result<List<RiderOrderVO>> listPendingOrders(@RequestHeader("X-Rider-Token") String tokenHeader) {
        log.debug("获取待配送订单列表");
        Long riderId = extractRiderId(tokenHeader);
        return Result.success(riderService.listPendingOrders(riderId));
    }

    /**
     * 获取进行中的配送订单列表
     * GET /api/delivery/orders/ongoing
     */
    @GetMapping("/orders/ongoing")
    public Result<List<RiderOrderVO>> listOngoingOrders(@RequestHeader("X-Rider-Token") String tokenHeader) {
        log.debug("获取进行中订单列表");
        Long riderId = extractRiderId(tokenHeader);
        return Result.success(riderService.listOngoingOrders(riderId));
    }

    /**
     * 骑手接单
     * PUT /api/delivery/order/{orderNo}/accept
     */
    @PutMapping("/order/{orderNo}/accept")
    public Result<Void> acceptOrder(@RequestHeader("X-Rider-Token") String tokenHeader,
                                     @PathVariable String orderNo) {
        log.info("骑手接单: orderNo={}", orderNo);
        Long riderId = extractRiderId(tokenHeader);
        riderService.acceptOrder(riderId, orderNo);
        return Result.success();
    }

    /**
     * 骑手到达商家
     * PUT /api/delivery/order/{orderNo}/arrive
     */
    @PutMapping("/order/{orderNo}/arrive")
    public Result<Void> arriveAtMerchant(@RequestHeader("X-Rider-Token") String tokenHeader,
                                          @PathVariable String orderNo) {
        log.info("骑手到达商家: orderNo={}", orderNo);
        Long riderId = extractRiderId(tokenHeader);
        riderService.arriveAtMerchant(riderId, orderNo);
        return Result.success();
    }

    /**
     * 骑手完成配送
     * PUT /api/delivery/order/{orderNo}/complete
     */
    @PutMapping("/order/{orderNo}/complete")
    public Result<Void> completeDelivery(@RequestHeader("X-Rider-Token") String tokenHeader,
                                          @PathVariable String orderNo) {
        log.info("骑手完成配送: orderNo={}", orderNo);
        Long riderId = extractRiderId(tokenHeader);
        riderService.completeDelivery(riderId, orderNo);
        return Result.success();
    }

    /**
     * 更新骑手位置
     * PUT /api/delivery/rider/location
     */
    @PutMapping("/rider/location")
    public Result<Void> updateLocation(@RequestHeader("X-Rider-Token") String tokenHeader,
                                        @Valid @RequestBody RiderLocationDTO dto) {
        log.debug("更新骑手位置");
        Long riderId = extractRiderId(tokenHeader);
        riderService.updateLocation(riderId, dto.getLatitude(), dto.getLongitude());
        return Result.success();
    }

    /**
     * 切换骑手在线状态
     * PUT /api/delivery/rider/status?online=true
     */
    @PutMapping("/rider/status")
    public Result<Void> toggleOnlineStatus(@RequestHeader("X-Rider-Token") String tokenHeader,
                                            @RequestParam boolean online) {
        log.info("切换骑手在线状态: online={}", online);
        Long riderId = extractRiderId(tokenHeader);
        riderService.toggleOnlineStatus(riderId, online);
        return Result.success();
    }

    /**
     * 获取骑手收入统计
     * GET /api/delivery/statistics/income?period=daily&startDate=...&endDate=...
     */
    @GetMapping("/statistics/income")
    public Result<IncomeStatisticsVO> getIncomeStatistics(@RequestHeader("X-Rider-Token") String tokenHeader,
                                                           @RequestParam(required = false) String period,
                                                           @RequestParam(required = false) String startDate,
                                                           @RequestParam(required = false) String endDate) {
        log.debug("获取骑手收入统计");
        Long riderId = extractRiderId(tokenHeader);
        RiderIncomeQueryDTO dto = new RiderIncomeQueryDTO();
        dto.setPeriod(period);
        if (startDate != null) {
            dto.setStartDate(java.time.LocalDate.parse(startDate));
        }
        if (endDate != null) {
            dto.setEndDate(java.time.LocalDate.parse(endDate));
        }
        return Result.success(riderService.getIncomeStatistics(riderId, dto));
    }

    /**
     * 从 X-Rider-Token 请求头中提取骑手ID
     * 支持 "Bearer <token>" 或直接传 token 两种格式
     */
    private Long extractRiderId(String tokenHeader) {
        String token = tokenHeader;
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.extractUserId(token);
    }
}
