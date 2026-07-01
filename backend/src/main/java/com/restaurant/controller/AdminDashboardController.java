package com.restaurant.controller;

import com.restaurant.common.response.Result;
import com.restaurant.mapper.*;
import com.restaurant.model.entity.Merchant;
import com.restaurant.model.entity.Order;
import com.restaurant.model.entity.User;
import com.restaurant.model.vo.AdminDashboardStatsVO;
import com.restaurant.model.vo.ChartItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * 管理后台仪表盘控制器
 * API路径: /api/admin/dashboard/**
 */
@Slf4j
@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final OrderMapper orderMapper;

    /**
     * 获取仪表盘统计数据
     * GET /api/admin/dashboard/data
     */
    @GetMapping("/data")
    public Result<AdminDashboardStatsVO> getStats() {
        log.debug("获取仪表盘统计数据");

        AdminDashboardStatsVO stats = new AdminDashboardStatsVO();

        // 总用户数
        long totalUsers = userMapper.selectCount(null);
        stats.setTotalUsers(totalUsers);

        // 总商家数（仅统计审核通过的）
        long totalMerchants = merchantMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getApprovalStatus, 1));
        stats.setTotalMerchants(totalMerchants);

        // 今日订单数和收入
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay().minusNanos(1);

        List<Order> todayOrders = orderMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order>()
                        .ge(Order::getCreateTime, startOfDay)
                        .le(Order::getCreateTime, endOfDay));

        stats.setTodayOrders((long) todayOrders.size());

        double todayRevenue = todayOrders.stream()
                .filter(o -> o.getActualAmount() != null)
                .mapToDouble(o -> o.getActualAmount().doubleValue())
                .sum();
        stats.setTodayRevenue(String.format("%.2f", todayRevenue));

        // 近7天订单趋势
        List<Long> orderTrend = new ArrayList<>();
        List<String> dateLabels = new ArrayList<>();
        DateTimeFormatter shortFmt = DateTimeFormatter.ofPattern("MM/dd");
        IntStream.rangeClosed(0, 6).forEach(i -> {
            LocalDate d = today.minusDays(6 - i);
            dateLabels.add(d.format(shortFmt));
            long count = orderMapper.selectCount(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order>()
                            .ge(Order::getCreateTime, d.atStartOfDay())
                            .lt(Order::getCreateTime, d.plusDays(1).atStartOfDay()));
            orderTrend.add(count);
        });
        stats.setOrderTrend(orderTrend);

        // 近7天收入趋势
        List<String> revenueTrend = new ArrayList<>();
        IntStream.rangeClosed(0, 6).forEach(i -> {
            LocalDate d = today.minusDays(6 - i);
            double rev = orderMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order>()
                            .ge(Order::getCreateTime, d.atStartOfDay())
                            .lt(Order::getCreateTime, d.plusDays(1).atStartOfDay()))
                    .stream()
                    .filter(o -> o.getActualAmount() != null)
                    .mapToDouble(o -> o.getActualAmount().doubleValue())
                    .sum();
            revenueTrend.add(String.format("%.0f", rev));
        });
        stats.setRevenueTrend(revenueTrend);

        // 商家品类分布（基于地址关键词简单分类）
        List<Merchant> allMerchants = merchantMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getApprovalStatus, 1));
        List<ChartItem> distribution = new ArrayList<>();
        distribution.add(new ChartItem("中餐", allMerchants.stream().filter(m ->
                m.getName() != null && (m.getName().contains("烤鸭") || m.getName().contains("川味") || m.getName().contains("北京")))
                .count()));
        distribution.add(new ChartItem("日料", allMerchants.stream().filter(m ->
                m.getName() != null && m.getName().contains("日式")).count()));
        distribution.add(new ChartItem("快餐", allMerchants.stream().filter(m ->
                m.getName() != null && m.getName().contains("快餐")).count()));
        distribution.add(new ChartItem("其他", allMerchants.stream().filter(m ->
                m.getName() != null && !m.getName().contains("烤鸭") && !m.getName().contains("川味")
                        && !m.getName().contains("北京") && !m.getName().contains("日式")
                        && !m.getName().contains("快餐")).count()));
        stats.setMerchantDistribution(distribution);

        return Result.success(stats);
    }
}
