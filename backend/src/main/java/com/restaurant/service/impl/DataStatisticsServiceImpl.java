package com.restaurant.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.mapper.MerchantMapper;
import com.restaurant.mapper.OrderMapper;
import com.restaurant.mapper.RiderMapper;
import com.restaurant.mapper.UserMapper;
import com.restaurant.model.entity.Merchant;
import com.restaurant.model.entity.Order;
import com.restaurant.model.entity.Rider;
import com.restaurant.model.entity.User;
import com.restaurant.model.vo.MerchantDataStatisticsVO;
import com.restaurant.model.vo.PlatformDataStatisticsVO;
import com.restaurant.service.DataStatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 数据统计服务实现类
 * 负责商家端和平台端的数据统计逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataStatisticsServiceImpl implements DataStatisticsService {

    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final RiderMapper riderMapper;

    /**
     * 获取商家统计数据
     * 根据商家ID查询该商家的今日、本月、历史订单数和收入，以及热销菜品排行
     *
     * @param merchantId 商家ID
     * @return 商家统计数据VO
     */
    @Override
    public MerchantDataStatisticsVO getMerchantStatistics(Long merchantId) {
        log.info("开始获取商家统计数据，商家ID: {}", merchantId);

        // 参数校验
        if (merchantId == null || merchantId <= 0) {
            throw new BusinessException(ResultCode.INVALID_PARAM);
        }

        // 校验商家是否存在
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException(ResultCode.MERCHANT_NOT_FOUND);
        }

        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // 查询该商家的所有订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getMerchantId, merchantId);
        List<Order> allOrders = orderMapper.selectList(wrapper);

        // 计算今日数据
        long todayOrders = allOrders.stream()
                .filter(o -> o.getCreateTime() != null && o.getCreateTime().toLocalDate().isEqual(today))
                .count();
        BigDecimal todayRevenue = allOrders.stream()
                .filter(o -> o.getCreateTime() != null && o.getCreateTime().toLocalDate().isEqual(today)
                        && o.getActualAmount() != null)
                .map(Order::getActualAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算本月数据
        long monthOrders = allOrders.stream()
                .filter(o -> o.getCreateTime() != null
                        && !o.getCreateTime().toLocalDate().isBefore(firstDayOfMonth))
                .count();
        BigDecimal monthRevenue = allOrders.stream()
                .filter(o -> o.getCreateTime() != null
                        && !o.getCreateTime().toLocalDate().isBefore(firstDayOfMonth)
                        && o.getActualAmount() != null)
                .map(Order::getActualAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算总数据
        long totalOrders = allOrders.size();
        BigDecimal totalRevenue = allOrders.stream()
                .filter(o -> o.getActualAmount() != null)
                .map(Order::getActualAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 构建热销菜品排行（使用占位数据，实际需关联订单明细表统计）
        List<MerchantDataStatisticsVO.RankItem> topDishes = buildTopDishesPlaceholder();

        // 构建近7天趋势数据
        List<Long> orderTrend = buildLast7DaysOrderTrend(allOrders, today);
        List<Double> revenueTrend = buildLast7DaysRevenueTrend(allOrders, today);

        // 组装返回结果
        MerchantDataStatisticsVO vo = new MerchantDataStatisticsVO();
        vo.setTodayOrders(todayOrders);
        vo.setTodayRevenue(todayRevenue.doubleValue());
        vo.setMonthOrders(monthOrders);
        vo.setMonthRevenue(monthRevenue.doubleValue());
        vo.setTotalOrders(totalOrders);
        vo.setTotalRevenue(totalRevenue.doubleValue());
        vo.setOrderTrend(orderTrend);
        vo.setRevenueTrend(revenueTrend);
        vo.setTopDishes(topDishes);

        log.info("商家统计数据获取完成，商家ID: {}, 今日订单: {}, 今日收入: {}",
                merchantId, todayOrders, todayRevenue);
        return vo;
    }

    /**
     * 获取平台统计数据
     * 统计全平台的用户、商家、骑手、订单等核心数据，以及近7天的收入和订单趋势
     *
     * @return 平台统计数据VO
     */
    @Override
    public PlatformDataStatisticsVO getPlatformStatistics() {
        log.info("开始获取平台统计数据");

        LocalDate today = LocalDate.now();
        LocalDateTime startOfToday = today.atStartOfDay();
        LocalDateTime endOfToday = today.atTime(LocalTime.MAX);

        // 统计用户数据：status=1表示正常用户
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getStatus, 1);
        List<User> activeUsers = userMapper.selectList(userWrapper);
        long totalUsers = activeUsers.size();

        // 今日新增用户：createTime在今天范围内
        long todayNewUsers = activeUsers.stream()
                .filter(u -> u.getCreateTime() != null
                        && !u.getCreateTime().isBefore(startOfToday)
                        && !u.getCreateTime().isAfter(endOfToday))
                .count();

        // 统计商家数据：approvalStatus=1表示审核通过的商家
        LambdaQueryWrapper<Merchant> merchantWrapper = new LambdaQueryWrapper<>();
        merchantWrapper.eq(Merchant::getApprovalStatus, 1);
        List<Merchant> approvedMerchants = merchantMapper.selectList(merchantWrapper);
        long totalMerchants = approvedMerchants.size();

        // 今日新增商家
        long todayNewMerchants = approvedMerchants.stream()
                .filter(m -> m.getCreateTime() != null
                        && !m.getCreateTime().isBefore(startOfToday)
                        && !m.getCreateTime().isAfter(endOfToday))
                .count();

        // 统计骑手数据：status=1表示正常骑手
        LambdaQueryWrapper<Rider> riderWrapper = new LambdaQueryWrapper<>();
        riderWrapper.eq(Rider::getStatus, 1);
        List<Rider> activeRiders = riderMapper.selectList(riderWrapper);
        long totalRiders = activeRiders.size();

        // 统计订单数据
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        List<Order> allOrders = orderMapper.selectList(orderWrapper);
        long totalOrders = allOrders.size();

        // 今日订单数
        long todayOrders = allOrders.stream()
                .filter(o -> o.getCreateTime() != null
                        && !o.getCreateTime().isBefore(startOfToday)
                        && !o.getCreateTime().isAfter(endOfToday))
                .count();

        // 今日收入
        BigDecimal todayRevenueBigDecimal = allOrders.stream()
                .filter(o -> o.getCreateTime() != null
                        && !o.getCreateTime().isBefore(startOfToday)
                        && !o.getCreateTime().isAfter(endOfToday)
                        && o.getActualAmount() != null)
                .map(Order::getActualAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 总收入
        BigDecimal totalRevenueBigDecimal = allOrders.stream()
                .filter(o -> o.getActualAmount() != null)
                .map(Order::getActualAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 构建近7天收入趋势
        List<Double> revenueTrend = buildLast7DaysRevenueTrend(allOrders, today);

        // 构建近7天订单趋势
        List<Long> orderTrend = buildLast7DaysOrderTrend(allOrders, today);

        // 组装返回结果
        PlatformDataStatisticsVO vo = new PlatformDataStatisticsVO();
        vo.setTotalUsers(totalUsers);
        vo.setTodayNewUsers(todayNewUsers);
        vo.setTotalMerchants(totalMerchants);
        vo.setTodayNewMerchants(todayNewMerchants);
        vo.setTotalRiders(totalRiders);
        vo.setTotalOrders(totalOrders);
        vo.setTodayOrders(todayOrders);
        vo.setTodayRevenue(todayRevenueBigDecimal.doubleValue());
        vo.setTotalRevenue(totalRevenueBigDecimal.doubleValue());
        vo.setRevenueTrend(revenueTrend);
        vo.setOrderTrend(orderTrend);

        log.info("平台统计数据获取完成，总用户: {}, 总商家: {}, 总骑手: {}, 总订单: {}",
                totalUsers, totalMerchants, totalRiders, totalOrders);
        return vo;
    }

    /**
     * 构建热销菜品排行占位数据
     * 实际项目中需要关联订单明细表（OrderItem）按菜品分组统计销量
     *
     * @return 热销菜品排行列表
     */
    private List<MerchantDataStatisticsVO.RankItem> buildTopDishesPlaceholder() {
        List<MerchantDataStatisticsVO.RankItem> topDishes = new ArrayList<>();

        MerchantDataStatisticsVO.RankItem item1 = new MerchantDataStatisticsVO.RankItem();
        item1.setName("招牌红烧肉");
        item1.setSales(326L);
        topDishes.add(item1);

        MerchantDataStatisticsVO.RankItem item2 = new MerchantDataStatisticsVO.RankItem();
        item2.setName("宫保鸡丁");
        item2.setSales(258L);
        topDishes.add(item2);

        MerchantDataStatisticsVO.RankItem item3 = new MerchantDataStatisticsVO.RankItem();
        item3.setName("麻婆豆腐");
        item3.setSales(195L);
        topDishes.add(item3);

        MerchantDataStatisticsVO.RankItem item4 = new MerchantDataStatisticsVO.RankItem();
        item4.setName("鱼香肉丝");
        item4.setSales(167L);
        topDishes.add(item4);

        MerchantDataStatisticsVO.RankItem item5 = new MerchantDataStatisticsVO.RankItem();
        item5.setName("番茄炒蛋");
        item5.setSales(143L);
        topDishes.add(item5);

        return topDishes;
    }

    /**
     * 构建近7天的订单数量趋势
     * 按日期倒序排列，每天统计订单数量
     *
     * @param allOrders 全部订单列表
     * @param today     今天日期
     * @return 近7天每日订单数列表
     */
    private List<Long> buildLast7DaysOrderTrend(List<Order> allOrders, LocalDate today) {
        List<Long> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            LocalDateTime startOfDay = day.atStartOfDay();
            LocalDateTime endOfDay = day.atTime(LocalTime.MAX);

            long count = allOrders.stream()
                    .filter(o -> o.getCreateTime() != null
                            && !o.getCreateTime().isBefore(startOfDay)
                            && !o.getCreateTime().isAfter(endOfDay))
                    .count();

            trend.add(count);
            log.debug("{} 订单数: {}", day.format(formatter), count);
        }

        return trend;
    }

    /**
     * 构建近7天的收入趋势
     * 按日期倒序排列，每天统计实付金额总和
     *
     * @param allOrders 全部订单列表
     * @param today     今天日期
     * @return 近7天每日收入列表
     */
    private List<Double> buildLast7DaysRevenueTrend(List<Order> allOrders, LocalDate today) {
        List<Double> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            LocalDateTime startOfDay = day.atStartOfDay();
            LocalDateTime endOfDay = day.atTime(LocalTime.MAX);

            double revenue = allOrders.stream()
                    .filter(o -> o.getCreateTime() != null
                            && !o.getCreateTime().isBefore(startOfDay)
                            && !o.getCreateTime().isAfter(endOfDay)
                            && o.getActualAmount() != null)
                    .mapToDouble(o -> o.getActualAmount() != null ? o.getActualAmount().doubleValue() : 0.0)
                    .sum();

            trend.add(revenue);
            log.debug("{} 收入: {}", day.format(formatter), revenue);
        }

        return trend;
    }
}
