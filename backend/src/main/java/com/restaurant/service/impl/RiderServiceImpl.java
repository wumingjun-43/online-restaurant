package com.restaurant.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.common.response.PageResult;
import com.restaurant.mapper.*;
import com.restaurant.model.dto.RiderIncomeQueryDTO;
import com.restaurant.model.dto.RiderLoginDTO;
import com.restaurant.model.entity.*;
import com.restaurant.model.vo.*;
import com.restaurant.security.JwtUtil;
import com.restaurant.service.RiderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 骑手服务实现类
 * 负责骑手注册、审核、配送订单管理、位置更新、收入统计等业务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RiderServiceImpl implements RiderService {

    private final RiderMapper riderMapper;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final MerchantMapper merchantMapper;
    private final JwtUtil jwtUtil;

    /**
     * 骑手注册
     * 先创建用户账号，再创建骑手档案，默认审核状态为待审核(0)
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(com.restaurant.model.dto.RiderRegistrationDTO dto) {
        // 检查手机号是否已被注册
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getPhone, dto.getPhone());
        User existingUser = userMapper.selectOne(userWrapper);
        if (existingUser != null) {
            log.warn("骑手注册失败: 手机号已存在, phone={}", dto.getPhone());
            throw new BusinessException(ResultCode.DUPLICATE_OPERATION);
        }

        // 创建用户账号
        User user = new User();
        user.setPhone(dto.getPhone());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setNickname(dto.getRealName());
        user.setStatus(1);
        userMapper.insert(user);

        // 创建骑手档案
        Rider rider = new Rider();
        rider.setUserId(user.getId());
        rider.setRealName(dto.getRealName());
        rider.setPhone(dto.getPhone());
        rider.setIdCard(dto.getIdCard());
        rider.setApprovalStatus(0); // 待审核
        rider.setStatus(0); // 待审核期间状态为禁用
        rider.setRating(BigDecimal.valueOf(5.0)); // 初始评分5.0
        rider.setTotalDelivered(0); // 初始完成单数0
        riderMapper.insert(rider);
        log.info("骑手注册成功: name={}, phone={}", dto.getRealName(), dto.getPhone());
    }

    /**
     * 获取骑手列表（分页）
     */
    @Override
    public PageResult<RiderVO> listRiders(int currentPage, int pageSize) {
        Page<Rider> page = new Page<>(currentPage, pageSize);
        Page<Rider> result = riderMapper.selectPage(page, new LambdaQueryWrapper<Rider>());

        List<RiderVO> voList = result.getRecords().stream().map(rider -> {
            RiderVO vo = new RiderVO();
            vo.setId(rider.getId());
            vo.setRealName(rider.getRealName());
            vo.setPhone(rider.getPhone());
            vo.setAvatar(rider.getAvatar());
            vo.setRating(rider.getRating() != null ? rider.getRating().doubleValue() : 0.0);
            vo.setTotalDelivered(rider.getTotalDelivered());
            vo.setCurrentOrderId(rider.getCurrentOrderId());
            vo.setLatitude(rider.getLatitude() != null ? rider.getLatitude().doubleValue() : 0.0);
            vo.setLongitude(rider.getLongitude() != null ? rider.getLongitude().doubleValue() : 0.0);
            return vo;
        }).collect(Collectors.toList());

        return PageResult.of(result.getTotal(), (int) result.getCurrent(), (int) result.getSize(), voList);
    }

    /**
     * 审核骑手
     */
    @Override
    public void approveRider(Long riderId, boolean approved, String reason) {
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null) {
            log.warn("审核骑手失败: 骑手不存在, riderId={}", riderId);
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        rider.setApprovalStatus(approved ? 1 : 2);
        rider.setStatus(approved ? 1 : 0);
        riderMapper.updateById(rider);
        log.info("骑手审核完成: riderId={}, realName={}, approved={}", riderId, rider.getRealName(), approved);
    }

    // ==================== 新增：骑手配送业务方法 ====================

    /**
     * 骑手登录
     * 1. 根据手机号查询骑手
     * 2. 验证审核状态和账号状态
     * 3. 验证密码（骑手注册时已设置密码）
     * 4. 生成 JWT Token
     */
    @Override
    public LoginResponseVO riderLogin(RiderLoginDTO dto) {
        log.info("骑手登录请求: phone={}", dto.getPhone());

        // 查询骑手
        LambdaQueryWrapper<Rider> riderWrapper = new LambdaQueryWrapper<>();
        riderWrapper.eq(Rider::getPhone, dto.getPhone());
        Rider rider = riderMapper.selectOne(riderWrapper);
        if (rider == null) {
            log.warn("骑手登录失败: 骑手不存在, phone={}", dto.getPhone());
            throw new BusinessException(ResultCode.ACCOUNT_NOT_FOUND);
        }

        // 检查审核状态
        if (rider.getApprovalStatus() == null || rider.getApprovalStatus() != 1) {
            log.warn("骑手登录失败: 审核未通过, phone={}, status={}", dto.getPhone(), rider.getApprovalStatus());
            throw new BusinessException(ResultCode.MERCHANT_NOT_APPROVED);
        }

        // 检查账号状态
        if (rider.getStatus() == 0) {
            log.warn("骑手登录失败: 账号已禁用, phone={}", dto.getPhone());
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // 验证密码（骑手注册时设置的密码存储在 sys_user 表中）
        if (rider.getUserId() != null) {
            User user = userMapper.selectById(rider.getUserId());
            if (user == null || !BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
                log.warn("骑手登录失败: 密码错误, phone={}", dto.getPhone());
                throw new BusinessException(ResultCode.PASSWORD_INCORRECT);
            }
        } else {
            log.warn("骑手登录失败: 未关联用户账号, phone={}", dto.getPhone());
            throw new BusinessException(ResultCode.ACCOUNT_NOT_FOUND);
        }

        // 生成 JWT Token，角色为 RIDER
        String token = jwtUtil.generateToken(rider.getPhone(), rider.getId(), "RIDER");

        // 构建响应
        LoginResponseVO vo = new LoginResponseVO();
        vo.setToken(token);
        vo.setUserId(rider.getId());
        vo.setRole("RIDER");
        vo.setExpiresAt(LocalDateTime.now(ZoneId.systemDefault()).plusHours(24));

        log.info("骑手登录成功: riderId={}, realName={}", rider.getId(), rider.getRealName());
        return vo;
    }

    /**
     * 获取待配送订单列表（状态为 3-待取餐 且未分配骑手的订单）
     */
    @Override
    public List<RiderOrderVO> listPendingOrders(Long riderId) {
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null || rider.getStatus() == 0) {
            throw new BusinessException(ResultCode.RIDER_NOT_AVAILABLE);
        }

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderStatus, 3)  // 待取餐
               .ne(Order::getRiderId, riderId)  // 排除自己已接的单
               .orderByAsc(Order::getCreateTime);

        List<Order> orders = orderMapper.selectList(wrapper);
        return buildRiderOrderVOList(orders, riderId);
    }

    /**
     * 获取进行中的配送订单列表（状态为 4-配送中）
     */
    @Override
    public List<RiderOrderVO> listOngoingOrders(Long riderId) {
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Order::getRiderId, riderId)
                .or()
                .eq(Order::getOrderStatus, 4))
               .in(Order::getOrderStatus, 4, 3)  // 配送中 + 待取餐
               .orderByDesc(Order::getUpdateTime);

        List<Order> orders = orderMapper.selectList(wrapper);
        return buildRiderOrderVOList(orders, riderId);
    }

    /**
     * 骑手接单
     * 将订单状态改为 4-配送中，分配给该骑手
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptOrder(Long riderId, String orderNo) {
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null || rider.getStatus() == 0) {
            throw new BusinessException(ResultCode.RIDER_NOT_ONLINE);
        }

        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (order.getOrderStatus() != 3) {
            throw new BusinessException(ResultCode.RIDER_ORDER_NOT_AVAILABLE);
        }
        if (order.getRiderId() != null && order.getRiderId() != 0L) {
            throw new BusinessException(ResultCode.RIDER_ORDER_NOT_AVAILABLE);
        }

        // 分配骑手，更新状态为配送中
        order.setRiderId(riderId);
        order.setOrderStatus(4);
        orderMapper.updateById(order);

        // 更新骑手当前订单
        rider.setCurrentOrderId(order.getId());
        riderMapper.updateById(rider);

        log.info("骑手接单成功: riderId={}, orderNo={}", riderId, orderNo);
    }

    /**
     * 骑手到达商家（取餐确认）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void arriveAtMerchant(Long riderId, String orderNo) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        if (order == null || !Objects.equals(order.getRiderId(), riderId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_ASSIGNED_TO_RIDER);
        }
        if (order.getOrderStatus() != 4) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        order.setPickedUpTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("骑手到达商家: riderId={}, orderNo={}", riderId, orderNo);
    }

    /**
     * 骑手完成配送（送达确认）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeDelivery(Long riderId, String orderNo) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        if (order == null || !Objects.equals(order.getRiderId(), riderId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_ASSIGNED_TO_RIDER);
        }
        if (order.getOrderStatus() != 4) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 更新订单状态为已完成
        order.setOrderStatus(5);
        order.setActualDeliveryTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 更新骑手统计数据
        Rider rider = riderMapper.selectById(riderId);
        if (rider != null) {
            rider.setCurrentOrderId(0L);
            rider.setTotalDelivered(rider.getTotalDelivered() + 1);
            riderMapper.updateById(rider);
        }

        log.info("骑手完成配送: riderId={}, orderNo={}", riderId, orderNo);
    }

    /**
     * 更新骑手位置
     */
    @Override
    public void updateLocation(Long riderId, BigDecimal latitude, BigDecimal longitude) {
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        rider.setLatitude(latitude);
        rider.setLongitude(longitude);
        riderMapper.updateById(rider);
        log.debug("骑手位置更新: riderId={}, lat={}, lng={}", riderId, latitude, longitude);
    }

    /**
     * 切换骑手在线状态
     */
    @Override
    public void toggleOnlineStatus(Long riderId, boolean online) {
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        // 如果正在配送中，不允许下线
        if (!online && rider.getCurrentOrderId() != null && rider.getCurrentOrderId() > 0) {
            throw new BusinessException(ResultCode.RIDER_ORDER_NOT_AVAILABLE);
        }
        rider.setStatus(online ? 1 : 0);
        riderMapper.updateById(rider);
        log.info("骑手状态切换: riderId={}, online={}", riderId, online);
    }

    /**
     * 获取骑手收入统计
     */
    @Override
    public IncomeStatisticsVO getIncomeStatistics(Long riderId, RiderIncomeQueryDTO dto) {
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        IncomeStatisticsVO vo = new IncomeStatisticsVO();
        vo.setPeriod(dto.getPeriod() != null ? dto.getPeriod() : "daily");

        // 默认查询最近7天
        LocalDate endDate = dto.getEndDate() != null ? dto.getEndDate() : LocalDate.now();
        LocalDate startDate = dto.getStartDate() != null ? dto.getStartDate() : endDate.minusDays(6);

        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<DailyIncomeVO> dailyBreakdown = new ArrayList<>();
        BigDecimal totalIncome = BigDecimal.ZERO;
        int totalOrders = 0;

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getRiderId, riderId)
               .eq(Order::getOrderStatus, 5)  // 已完成
               .ge(Order::getActualDeliveryTime, startDate.atStartOfDay())
               .le(Order::getActualDeliveryTime, endDate.plusDays(1).atStartOfDay())
               .orderByAsc(Order::getActualDeliveryTime);

        List<Order> orders = orderMapper.selectList(wrapper);

        // 按天聚合
        Map<String, List<Order>> groupedByDay = orders.stream()
                .filter(o -> o.getActualDeliveryTime() != null)
                .collect(Collectors.groupingBy(
                        o -> o.getActualDeliveryTime().toLocalDate().format(df),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        // 填充每天的数据（包括没有订单的天）
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            String dateStr = current.format(df);
            List<Order> dayOrders = groupedByDay.getOrDefault(dateStr, Collections.emptyList());
            BigDecimal dayIncome = dayOrders.stream()
                    .map(Order::getActualAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            dailyBreakdown.add(new DailyIncomeVO() {{
                setDate(dateStr);
                setIncome(dayIncome);
                setOrderCount(dayOrders.size());
            }});
            totalIncome = totalIncome.add(dayIncome);
            totalOrders += dayOrders.size();
            current = current.plusDays(1);
        }

        vo.setTotalIncome(totalIncome);
        vo.setTotalOrders(totalOrders);
        vo.setDailyBreakdown(dailyBreakdown);

        log.info("骑手收入统计: riderId={}, totalIncome={}, totalOrders={}", riderId, totalIncome, totalOrders);
        return vo;
    }

    /**
     * 将订单列表转换为骑手订单VO列表
     */
    private List<RiderOrderVO> buildRiderOrderVOList(List<Order> orders, Long riderId) {
        // 查询所有涉及的商家
        Set<Long> merchantIds = orders.stream()
                .map(Order::getMerchantId)
                .collect(Collectors.toSet());
        Map<Long, Merchant> merchantMap = new HashMap<>();
        if (!merchantIds.isEmpty()) {
            LambdaQueryWrapper<Merchant> mw = new LambdaQueryWrapper<>();
            mw.in(Merchant::getId, merchantIds);
            merchantMapper.selectList(mw).forEach(m -> merchantMap.put(m.getId(), m));
        }

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        Map<Long, Merchant> finalMerchantMap = merchantMap;

        return orders.stream().map(order -> {
            RiderOrderVO vo = new RiderOrderVO();
            vo.setOrderNo(order.getOrderNo());
            vo.setTotalAmount(order.getTotalAmount());
            vo.setActualAmount(order.getActualAmount());
            vo.setReceiverName(order.getReceiverName());
            vo.setReceiverPhone(order.getReceiverPhone());
            vo.setDeliveryAddress(order.getDeliveryAddress());
            vo.setRemark(order.getRemark());
            vo.setOrderStatus(order.getOrderStatus());
            vo.setCreateTime(order.getCreateTime() != null ? order.getCreateTime().format(dtf) : null);

            // 状态文本映射
            String[] statusTexts = {"待支付", "待商家确认", "制作中", "待取餐", "配送中", "已完成", "已取消"};
            vo.setOrderStatusText(order.getOrderStatus() != null && order.getOrderStatus() < statusTexts.length
                    ? statusTexts[order.getOrderStatus()] : "未知");

            // 商家信息
            Merchant merchant = finalMerchantMap.get(order.getMerchantId());
            if (merchant != null) {
                vo.setMerchantName(merchant.getName());
                vo.setMerchantAddress(merchant.getAddress());
                vo.setMerchantLatitude(merchant.getLatitude() != null ? merchant.getLatitude().doubleValue() : 0.0);
                vo.setMerchantLongitude(merchant.getLongitude() != null ? merchant.getLongitude().doubleValue() : 0.0);
            }

            return vo;
        }).collect(Collectors.toList());
    }
}
