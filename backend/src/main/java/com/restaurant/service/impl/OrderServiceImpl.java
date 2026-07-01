package com.restaurant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.enums.ResultCode;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.common.response.PageResult;
import com.restaurant.mapper.CartMapper;
import com.restaurant.mapper.DeliveryAddressMapper;
import com.restaurant.mapper.MenuItemMapper;
import com.restaurant.mapper.MerchantMapper;
import com.restaurant.mapper.OrderItemMapper;
import com.restaurant.mapper.OrderMapper;
import com.restaurant.mapper.UserCouponMapper;
import com.restaurant.model.dto.OrderCreateDTO;
import com.restaurant.model.dto.OrderQueryDTO;
import com.restaurant.model.entity.Cart;
import com.restaurant.model.entity.DeliveryAddress;
import com.restaurant.model.entity.MenuItem;
import com.restaurant.model.entity.Merchant;
import com.restaurant.model.entity.Order;
import com.restaurant.model.entity.OrderItem;
import com.restaurant.model.entity.UserCoupon;
import com.restaurant.model.vo.OrderDetailVO;
import com.restaurant.model.vo.OrderItemVO;
import com.restaurant.model.vo.OrderStatusVO;
import com.restaurant.model.vo.OrderVO;
import com.restaurant.model.vo.RiderVO;
import com.restaurant.service.OrderService;
import com.restaurant.websocket.OrderWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 订单服务实现类
 * 负责处理订单创建、支付、状态流转、取消等核心业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final MenuItemMapper menuItemMapper;
    private final MerchantMapper merchantMapper;
    private final DeliveryAddressMapper deliveryAddressMapper;
    private final UserCouponMapper userCouponMapper;
    private final OrderWebSocketHandler webSocketHandler;

    /**
     * 订单状态常量：待支付
     */
    private static final int STATUS_PENDING_PAYMENT = 0;
    /**
     * 订单状态常量：待商家确认
     */
    private static final int STATUS_PENDING_CONFIRMATION = 1;
    /**
     * 订单状态常量：制作中
     */
    private static final int STATUS_MAKING = 2;
    /**
     * 订单状态常量：待取餐
     */
    private static final int STATUS_PICKUP_READY = 3;
    /**
     * 订单状态常量：配送中
     */
    private static final int STATUS_DELIVERING = 4;
    /**
     * 订单状态常量：已完成
     */
    private static final int STATUS_COMPLETED = 5;
    /**
     * 订单状态常量：已取消
     */
    private static final int STATUS_CANCELLED = 6;

    /**
     * 创建订单
     * 校验购物车非空，校验商家存在且审核通过，计算订单总金额，创建订单及订单项记录，清空购物车
     *
     * @param userId 用户ID
     * @param dto    订单创建信息
     * @return 订单编号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(Long userId, OrderCreateDTO dto) {
        log.info("用户 {} 尝试创建订单，商家ID: {}", userId, dto.getMerchantId());

        // 校验商家是否存在
        LambdaQueryWrapper<Merchant> merchantWrapper = Wrappers.lambdaQuery(Merchant.class);
        merchantWrapper.eq(Merchant::getId, dto.getMerchantId());
        Merchant merchant = merchantMapper.selectOne(merchantWrapper);
        if (merchant == null) {
            log.warn("商家不存在，商家ID: {}", dto.getMerchantId());
            throw new BusinessException(ResultCode.MERCHANT_NOT_FOUND);
        }

        // 校验商家审核状态（仅审核通过的商家可接单）
        if (merchant.getApprovalStatus() == null || merchant.getApprovalStatus() != 1) {
            log.warn("商家审核未通过，商家ID: {}", dto.getMerchantId());
            throw new BusinessException(ResultCode.MERCHANT_NOT_APPROVED);
        }

        // 校验商家是否营业中
        if (merchant.getBusinessStatus() == null || merchant.getBusinessStatus() != 1) {
            log.warn("商家已打烊，商家ID: {}", dto.getMerchantId());
            throw new BusinessException(ResultCode.MERCHANT_CLOSED);
        }

        // 校验收货地址是否存在
        LambdaQueryWrapper<DeliveryAddress> addressWrapper = Wrappers.lambdaQuery(DeliveryAddress.class);
        addressWrapper.eq(DeliveryAddress::getId, dto.getAddressId())
                     .eq(DeliveryAddress::getUserId, userId);
        DeliveryAddress address = deliveryAddressMapper.selectOne(addressWrapper);
        if (address == null) {
            log.warn("收货地址不存在，地址ID: {}", dto.getAddressId());
            throw new BusinessException(ResultCode.ADDRESS_NOT_FOUND);
        }

        // 从购物车获取该商家的商品（按商家ID和用户ID查询）
        LambdaQueryWrapper<Cart> cartWrapper = Wrappers.lambdaQuery(Cart.class);
        cartWrapper.eq(Cart::getUserId, userId)
                   .eq(Cart::getMerchantId, dto.getMerchantId());
        List<Cart> cartItems = cartMapper.selectList(cartWrapper);
        if (cartItems == null || cartItems.isEmpty()) {
            log.warn("用户 {} 的商家 {} 购物车为空", userId, dto.getMerchantId());
            throw new BusinessException(ResultCode.CART_EMPTY);
        }

        // 计算订单总金额和明细
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (Cart cartItem : cartItems) {
            // 查询菜品详情
            LambdaQueryWrapper<MenuItem> menuItemWrapper = Wrappers.lambdaQuery(MenuItem.class);
            menuItemWrapper.eq(MenuItem::getId, cartItem.getMenuItemId());
            MenuItem menuItem = menuItemMapper.selectOne(menuItemWrapper);
            if (menuItem == null) {
                log.warn("菜品不存在，菜品ID: {}", cartItem.getMenuItemId());
                throw new BusinessException(ResultCode.MENU_ITEM_NOT_FOUND);
            }

            // 校验菜品是否上架
            if (menuItem.getStatus() == null || menuItem.getStatus() != 1) {
                log.warn("菜品已下架，菜品ID: {}", cartItem.getMenuItemId());
                throw new BusinessException(ResultCode.MENU_ITEM_SOLD_OUT);
            }

            // 校验库存
            if (menuItem.getStock() != null && menuItem.getStock() > 0
                    && menuItem.getStock() < cartItem.getQuantity()) {
                log.warn("菜品库存不足，菜品ID: {}, 需求数量: {}", cartItem.getMenuItemId(), cartItem.getQuantity());
                throw new BusinessException(ResultCode.MENU_ITEM_SOLD_OUT);
            }

            // 累加总金额
            BigDecimal itemTotal = menuItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            // 构建订单项
            OrderItem orderItem = new OrderItem();
            orderItem.setMenuItemId(menuItem.getId());
            orderItem.setMenuItemName(menuItem.getName());
            orderItem.setImage(menuItem.getImage());
            orderItem.setPrice(menuItem.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setSpecIds(cartItem.getSpecIds());
            orderItem.setRemark(cartItem.getRemark());
            orderItems.add(orderItem);
        }

        // 计算配送费（使用商家配置的配送费）
        BigDecimal deliveryFee = merchant.getDeliveryFee() != null ? merchant.getDeliveryFee() : BigDecimal.ZERO;

        // 处理优惠券抵扣
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (dto.getCouponId() != null && dto.getCouponId() > 0) {
            LambdaQueryWrapper<UserCoupon> couponWrapper = Wrappers.lambdaQuery(UserCoupon.class);
            couponWrapper.eq(UserCoupon::getId, dto.getCouponId())
                         .eq(UserCoupon::getUserId, userId)
                         .eq(UserCoupon::getStatus, 0);
            UserCoupon userCoupon = userCouponMapper.selectOne(couponWrapper);
            if (userCoupon != null) {
                // TODO: 根据优惠券类型计算抵扣金额
                discountAmount = BigDecimal.ZERO;
            }
        }

        // 计算实付金额
        BigDecimal actualAmount = totalAmount.add(deliveryFee).subtract(discountAmount);

        // 校验是否达到起送金额
        if (merchant.getMinOrderAmount() != null && totalAmount.compareTo(merchant.getMinOrderAmount()) < 0) {
            log.warn("未达到起送金额，当前金额: {}, 起送金额: {}", totalAmount, merchant.getMinOrderAmount());
            throw new BusinessException(ResultCode.MIN_ORDER_AMOUNT_NOT_MET);
        }

        // 生成订单编号（时间戳 + 随机字符串）
        String orderNo = generateOrderNo();

        // 创建订单实体
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setMerchantId(dto.getMerchantId());
        order.setRiderId(0L);
        order.setTotalAmount(totalAmount);
        order.setDeliveryFee(deliveryFee);
        order.setDiscountAmount(discountAmount);
        order.setActualAmount(actualAmount);
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setOrderStatus(STATUS_PENDING_PAYMENT);
        order.setCancelReason(null);
        order.setDeliveryAddress(buildDeliveryAddress(address));
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setRemark(dto.getRemark());
        // 预计送达时间为下单后30分钟
        order.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(30));

        // 插入订单记录
        orderMapper.insert(order);
        log.info("订单创建成功，订单编号: {}, 用户ID: {}, 金额: {}", orderNo, userId, actualAmount);

        // 批量插入订单项
        Long orderId = order.getId();
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrderId(orderId);
            orderItemMapper.insert(orderItem);
        }
        log.info("订单项插入成功，订单ID: {}, 共 {} 项", orderId, orderItems.size());

        // 清空购物车中该商家的商品
        cartMapper.delete(cartWrapper);
        log.info("购物车清空成功，用户ID: {}, 商家ID: {}", userId, dto.getMerchantId());

        // 如果使用了优惠券，标记为已使用
        if (dto.getCouponId() != null && dto.getCouponId() > 0 && discountAmount.compareTo(BigDecimal.ZERO) > 0) {
            LambdaQueryWrapper<UserCoupon> updateWrapper = Wrappers.lambdaQuery(UserCoupon.class);
            updateWrapper.eq(UserCoupon::getId, dto.getCouponId())
                         .eq(UserCoupon::getUserId, userId)
                         .eq(UserCoupon::getStatus, 0);
            UserCoupon couponToUpdate = userCouponMapper.selectOne(updateWrapper);
            if (couponToUpdate != null) {
                couponToUpdate.setStatus(1);
                couponToUpdate.setOrderId(orderId);
                couponToUpdate.setUsedTime(LocalDateTime.now());
                userCouponMapper.updateById(couponToUpdate);
            }
        }

        return orderNo;
    }

    /**
     * 查询订单列表（分页）
     * 根据用户ID分页查询订单，支持按订单状态和关键词筛选
     *
     * @param userId 用户ID
     * @param dto    查询条件
     * @return 分页结果
     */
    @Override
    public PageResult<OrderVO> listOrders(Long userId, OrderQueryDTO dto) {
        log.info("用户 {} 查询订单列表，页码: {}, 每页大小: {}", userId, dto.getCurrentPage(), dto.getPageSize());

        // 构建分页对象
        Page<Order> page = new Page<>(dto.getCurrentPage(), dto.getPageSize());

        // 使用 LambdaQueryWrapper 构建查询条件
        LambdaQueryWrapper<Order> wrapper = Wrappers.lambdaQuery(Order.class);
        wrapper.eq(Order::getUserId, userId);

        // 按订单状态筛选
        if (dto.getOrderStatus() != null) {
            wrapper.eq(Order::getOrderStatus, dto.getOrderStatus());
        }

        // 按关键词搜索（订单编号）
        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            wrapper.like(Order::getOrderNo, dto.getKeyword());
        }

        // 按创建时间倒序排列
        wrapper.orderByDesc(Order::getCreateTime);

        // 执行分页查询
        Page<Order> orderPage = orderMapper.selectPage(page, wrapper);

        // 将 Order 实体转换为 OrderVO
        List<OrderVO> voList = new ArrayList<>();
        for (Order order : orderPage.getRecords()) {
            OrderVO vo = convertToOrderVO(order);
            voList.add(vo);
        }

        // 构建分页结果
        PageResult<OrderVO> result = PageResult.of(
                orderPage.getTotal(),
                dto.getCurrentPage(),
                dto.getPageSize(),
                voList
        );

        log.info("用户 {} 订单列表查询完成，共 {} 条记录", userId, result.getTotal());
        return result;
    }

    /**
     * 查询订单详情
     * 根据订单编号查询订单及订单项信息，组装 OrderDetailVO 返回
     *
     * @param orderNo 订单编号
     * @return 订单详情VO
     */
    @Override
    public OrderDetailVO getOrderDetail(String orderNo) {
        log.info("查询订单详情，订单编号: {}", orderNo);

        // 根据订单编号查询订单
        LambdaQueryWrapper<Order> wrapper = Wrappers.lambdaQuery(Order.class);
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);
        if (order == null) {
            log.warn("订单不存在，订单编号: {}", orderNo);
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        // 构建订单详情VO
        OrderDetailVO detailVO = new OrderDetailVO();
        detailVO.setId(order.getId());
        detailVO.setOrderNo(order.getOrderNo());
        detailVO.setTotalAmount(order.getTotalAmount() != null ? order.getTotalAmount().doubleValue() : 0.0);
        detailVO.setDeliveryFee(order.getDeliveryFee() != null ? order.getDeliveryFee().doubleValue() : 0.0);
        detailVO.setDiscountAmount(order.getDiscountAmount() != null ? order.getDiscountAmount().doubleValue() : 0.0);
        detailVO.setActualAmount(order.getActualAmount() != null ? order.getActualAmount().doubleValue() : 0.0);
        detailVO.setPaymentMethod(order.getPaymentMethod());
        detailVO.setOrderStatus(order.getOrderStatus());
        detailVO.setDeliveryAddress(order.getDeliveryAddress());
        detailVO.setReceiverName(order.getReceiverName());
        detailVO.setReceiverPhone(order.getReceiverPhone());
        detailVO.setCreateTime(order.getCreateTime());
        detailVO.setEstimatedDeliveryTime(order.getEstimatedDeliveryTime());
        detailVO.setActualDeliveryTime(order.getActualDeliveryTime());
        detailVO.setRemark(order.getRemark());

        // 查询商家信息
        LambdaQueryWrapper<Merchant> merchantWrapper = Wrappers.lambdaQuery(Merchant.class);
        merchantWrapper.eq(Merchant::getId, order.getMerchantId());
        Merchant merchant = merchantMapper.selectOne(merchantWrapper);
        if (merchant != null) {
            detailVO.setMerchantName(merchant.getName());
            detailVO.setMerchantLogo(merchant.getLogo());
        }

        // 查询订单项列表
        LambdaQueryWrapper<OrderItem> itemWrapper = Wrappers.lambdaQuery(OrderItem.class);
        itemWrapper.eq(OrderItem::getOrderId, order.getId());
        List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);

        List<OrderItemVO> itemVOs = new ArrayList<>();
        for (OrderItem item : orderItems) {
            OrderItemVO itemVO = new OrderItemVO();
            itemVO.setMenuItemName(item.getMenuItemName());
            itemVO.setImage(item.getImage());
            itemVO.setPrice(item.getPrice() != null ? item.getPrice().doubleValue() : 0.0);
            itemVO.setQuantity(item.getQuantity());
            itemVO.setSpecIds(item.getSpecIds());
            itemVO.setRemark(item.getRemark());
            itemVOs.add(itemVO);
        }
        detailVO.setItems(itemVOs);

        // 查询骑手信息
        if (order.getRiderId() != null && order.getRiderId() > 0) {
            // TODO: 通过 RiderMapper 查询骑手信息并设置到 VO 中
            RiderVO riderVO = new RiderVO();
            riderVO.setId(order.getRiderId());
            detailVO.setRiderInfo(riderVO);
        }

        // TODO: 查询是否已评价

        log.info("订单详情查询完成，订单编号: {}", orderNo);
        return detailVO;
    }

    /**
     * 取消订单
     * 根据订单编号查询订单，验证用户归属和订单状态，将订单状态更新为已取消并记录取消原因
     *
     * @param orderNo 订单编号
     * @param userId  用户ID
     * @param reason  取消原因
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(String orderNo, Long userId, String reason) {
        log.info("用户 {} 尝试取消订单，订单编号: {}", userId, orderNo);

        // 根据订单编号查询订单
        LambdaQueryWrapper<Order> wrapper = Wrappers.lambdaQuery(Order.class);
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);
        if (order == null) {
            log.warn("订单不存在，订单编号: {}", orderNo);
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        // 验证订单归属
        if (!order.getUserId().equals(userId)) {
            log.warn("用户 {} 无权取消订单 {}", userId, orderNo);
            throw new BusinessException(ResultCode.ACCESS_DENIED);
        }

        // 校验订单状态是否允许取消（仅待支付和待确认状态的订单可以取消）
        if (order.getOrderStatus() != STATUS_PENDING_PAYMENT
                && order.getOrderStatus() != STATUS_PENDING_CONFIRMATION) {
            log.warn("订单 {} 当前状态为 {}，不允许取消", orderNo, order.getOrderStatus());
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 更新订单状态为已取消，记录取消原因
        order.setOrderStatus(STATUS_CANCELLED);
        order.setCancelReason(reason);
        orderMapper.updateById(order);

        log.info("订单 {} 取消成功，取消原因: {}", orderNo, reason);
    }

    /**
     * 确认收货
     * 根据订单编号查询订单，验证用户归属和订单状态，将订单状态更新为已完成并记录送达时间
     *
     * @param orderNo 订单编号
     * @param userId  用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceipt(String orderNo, Long userId) {
        log.info("用户 {} 尝试确认收货，订单编号: {}", userId, orderNo);

        // 根据订单编号查询订单
        LambdaQueryWrapper<Order> wrapper = Wrappers.lambdaQuery(Order.class);
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);
        if (order == null) {
            log.warn("订单不存在，订单编号: {}", orderNo);
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        // 验证订单归属
        if (!order.getUserId().equals(userId)) {
            log.warn("用户 {} 无权操作订单 {}", userId, orderNo);
            throw new BusinessException(ResultCode.ACCESS_DENIED);
        }

        // 校验订单状态必须为配送中
        if (order.getOrderStatus() != STATUS_DELIVERING) {
            log.warn("订单 {} 当前状态为 {}，无法确认收货", orderNo, order.getOrderStatus());
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 更新订单状态为已完成，记录实际送达时间
        order.setOrderStatus(STATUS_COMPLETED);
        order.setActualDeliveryTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("订单 {} 确认收货成功", orderNo);
    }

    /**
     * 支付订单
     * 根据订单编号查询订单，验证用户归属和订单状态，更新支付方式和支付时间
     *
     * @param orderNo       订单编号
     * @param userId        用户ID
     * @param paymentMethod 支付方式
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(String orderNo, Long userId, String paymentMethod) {
        log.info("用户 {} 尝试支付订单，订单编号: {}, 支付方式: {}", userId, orderNo, paymentMethod);

        // 根据订单编号查询订单
        LambdaQueryWrapper<Order> wrapper = Wrappers.lambdaQuery(Order.class);
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);
        if (order == null) {
            log.warn("订单不存在，订单编号: {}", orderNo);
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        // 验证订单归属
        if (!order.getUserId().equals(userId)) {
            log.warn("用户 {} 无权支付订单 {}", userId, orderNo);
            throw new BusinessException(ResultCode.ACCESS_DENIED);
        }

        // 校验订单状态必须为待支付
        if (order.getOrderStatus() != STATUS_PENDING_PAYMENT) {
            log.warn("订单 {} 当前状态为 {}，无法支付", orderNo, order.getOrderStatus());
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 更新订单状态为待商家确认，记录支付方式和支付时间
        order.setOrderStatus(STATUS_PENDING_CONFIRMATION);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 推送订单状态变更通知
        webSocketHandler.pushOrderStatus(orderNo, STATUS_PENDING_CONFIRMATION, "待商家确认");

        log.info("订单 {} 支付成功，支付方式: {}", orderNo, paymentMethod);
    }

    /**
     * 查询订单状态（用于订单追踪页面）
     * 根据订单编号查询订单，构建 OrderStatusVO 返回状态信息
     *
     * @param orderNo 订单编号
     * @return 订单状态VO
     */
    @Override
    public OrderStatusVO getOrderStatus(String orderNo) {
        log.info("查询订单状态，订单编号: {}", orderNo);

        // 根据订单编号查询订单
        LambdaQueryWrapper<Order> wrapper = Wrappers.lambdaQuery(Order.class);
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(wrapper);
        if (order == null) {
            log.warn("订单不存在，订单编号: {}", orderNo);
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }

        // 构建状态VO
        OrderStatusVO statusVO = new OrderStatusVO();
        statusVO.setOrderNo(order.getOrderNo());
        statusVO.setOrderStatus(order.getOrderStatus());
        statusVO.setStatusDesc(getStatusDescription(order.getOrderStatus()));
        statusVO.setCreateTime(order.getCreateTime());
        statusVO.setPaymentTime(order.getPaymentTime());
        statusVO.setEstimatedDeliveryTime(order.getEstimatedDeliveryTime());
        statusVO.setActualDeliveryTime(order.getActualDeliveryTime());
        statusVO.setCurrentNodeDesc(getCurrentNodeDescription(order.getOrderStatus()));

        log.info("订单 {} 状态查询完成: {}", orderNo, statusVO.getStatusDesc());
        return statusVO;
    }

    /**
     * 管理后台订单列表（不按用户ID过滤）
     */
    @Override
    public PageResult<OrderVO> listAdminOrders(int currentPage, int pageSize, String orderNo, Integer orderStatus) {
        log.info("管理后台查询订单列表，页码: {}, 每页大小: {}", currentPage, pageSize);

        Page<Order> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<Order> wrapper = Wrappers.lambdaQuery(Order.class);

        // 按订单编号关键词搜索
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.like(Order::getOrderNo, orderNo);
        }

        // 按订单状态筛选
        if (orderStatus != null) {
            wrapper.eq(Order::getOrderStatus, orderStatus);
        }

        // 按创建时间倒序排列
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = orderMapper.selectPage(page, wrapper);

        List<OrderVO> voList = new ArrayList<>();
        for (Order order : orderPage.getRecords()) {
            voList.add(convertToOrderVO(order));
        }

        return PageResult.of(orderPage.getTotal(), currentPage, pageSize, voList);
    }

    /**
     * 商家确认接单（状态：待确认 → 制作中）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merchantConfirmOrder(String orderNo) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (order.getOrderStatus() != STATUS_PENDING_CONFIRMATION) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setOrderStatus(STATUS_MAKING);
        orderMapper.updateById(order);
        webSocketHandler.pushOrderStatus(orderNo, STATUS_MAKING, "制作中");
        log.info("商家确认接单: orderNo={}", orderNo);
    }

    /**
     * 商家出餐完成（状态：制作中 → 待取餐，触发骑手端新订单通知）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merchantReadyForPickup(String orderNo) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (order.getOrderStatus() != STATUS_MAKING) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        order.setOrderStatus(STATUS_PICKUP_READY);
        orderMapper.updateById(order);

        // 推送订单状态变更给用户端
        webSocketHandler.pushOrderStatus(orderNo, STATUS_PICKUP_READY, "待取餐");

        // 广播新订单通知骑手端
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("orderNo", orderNo);
        orderData.put("merchantName", order.getMerchantId().toString());
        orderData.put("totalAmount", order.getTotalAmount().toString());
        webSocketHandler.pushNewOrder(orderNo, orderData);

        log.info("商家出餐完成，等待骑手取餐: orderNo={}", orderNo);
    }

    /**
     * 生成订单编号
     * 使用当前时间戳（秒级）加上UUID的前8位字符组成唯一订单编号
     *
     * @return 订单编号
     */
    private String generateOrderNo() {
        long timestamp = System.currentTimeMillis() / 1000;
        String uuidSuffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "ORD" + timestamp + uuidSuffix;
    }

    /**
     * 构建配送地址字符串
     * 将收货地址的各个字段拼接成完整的地址描述
     *
     * @param address 收货地址实体
     * @return 完整地址字符串
     */
    private String buildDeliveryAddress(DeliveryAddress address) {
        StringBuilder sb = new StringBuilder();
        sb.append(address.getProvince()).append(" ")
          .append(address.getCity()).append(" ")
          .append(address.getDistrict()).append(" ")
          .append(address.getDetailAddress());
        return sb.toString();
    }

    /**
     * 将 Order 实体转换为 OrderVO
     * 提取订单基本信息并填充到视图对象中
     *
     * @param order 订单实体
     * @return 订单VO
     */
    private OrderVO convertToOrderVO(Order order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setTotalAmount(order.getTotalAmount() != null ? order.getTotalAmount().doubleValue() : 0.0);
        vo.setDeliveryFee(order.getDeliveryFee() != null ? order.getDeliveryFee().doubleValue() : 0.0);
        vo.setDiscountAmount(order.getDiscountAmount() != null ? order.getDiscountAmount().doubleValue() : 0.0);
        vo.setActualAmount(order.getActualAmount() != null ? order.getActualAmount().doubleValue() : 0.0);
        vo.setPaymentMethod(order.getPaymentMethod());
        vo.setOrderStatus(order.getOrderStatus());
        vo.setDeliveryAddress(order.getDeliveryAddress());
        vo.setReceiverName(order.getReceiverName());
        vo.setReceiverPhone(order.getReceiverPhone());
        vo.setCreateTime(order.getCreateTime());
        vo.setEstimatedDeliveryTime(order.getEstimatedDeliveryTime());
        vo.setActualDeliveryTime(order.getActualDeliveryTime());

        // 查询商家信息填充名称和Logo
        LambdaQueryWrapper<Merchant> merchantWrapper = Wrappers.lambdaQuery(Merchant.class);
        merchantWrapper.eq(Merchant::getId, order.getMerchantId());
        Merchant merchant = merchantMapper.selectOne(merchantWrapper);
        if (merchant != null) {
            vo.setMerchantName(merchant.getName());
            vo.setMerchantLogo(merchant.getLogo());
        }

        return vo;
    }

    /**
     * 获取订单状态描述
     * 根据订单状态码返回对应的中文描述
     *
     * @param orderStatus 订单状态码
     * @return 状态描述
     */
    private String getStatusDescription(Integer orderStatus) {
        if (orderStatus == null) {
            return "未知状态";
        }
        switch (orderStatus) {
            case STATUS_PENDING_PAYMENT:
                return "待支付";
            case STATUS_PENDING_CONFIRMATION:
                return "待商家确认";
            case STATUS_MAKING:
                return "制作中";
            case STATUS_PICKUP_READY:
                return "待取餐";
            case STATUS_DELIVERING:
                return "配送中";
            case STATUS_COMPLETED:
                return "已完成";
            case STATUS_CANCELLED:
                return "已取消";
            default:
                return "未知状态";
        }
    }

    /**
     * 获取当前节点描述
     * 根据订单状态返回当前所处的配送节点描述
     *
     * @param orderStatus 订单状态码
     * @return 当前节点描述
     */
    private String getCurrentNodeDescription(Integer orderStatus) {
        if (orderStatus == null) {
            return "订单创建成功";
        }
        switch (orderStatus) {
            case STATUS_PENDING_PAYMENT:
                return "等待您完成支付";
            case STATUS_PENDING_CONFIRMATION:
                return "商家正在确认订单";
            case STATUS_MAKING:
                return "商家正在为您制作餐品";
            case STATUS_PICKUP_READY:
                return "餐品已准备好，骑手正在取餐";
            case STATUS_DELIVERING:
                return "骑手正在配送中";
            case STATUS_COMPLETED:
                return "订单已完成，感谢您的用餐";
            case STATUS_CANCELLED:
                return "订单已取消";
            default:
                return "订单状态异常";
        }
    }
}
