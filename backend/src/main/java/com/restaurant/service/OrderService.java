package com.restaurant.service;

import com.restaurant.common.response.PageResult;
import com.restaurant.model.dto.OrderCreateDTO;
import com.restaurant.model.dto.OrderQueryDTO;
import com.restaurant.model.vo.OrderDetailVO;
import com.restaurant.model.vo.OrderStatusVO;
import com.restaurant.model.vo.OrderVO;

import java.util.List;

/**
 * 订单服务接口
 * 处理订单创建、支付、状态流转、取消等核心业务
 */
public interface OrderService {

    /**
     * 创建订单
     * @param userId 用户ID
     * @param dto 订单创建信息
     * @return 订单编号
     */
    String createOrder(Long userId, OrderCreateDTO dto);

    /**
     * 查询订单列表（分页）
     * @param userId 用户ID
     * @param dto 查询条件
     * @return 分页结果
     */
    PageResult<OrderVO> listOrders(Long userId, OrderQueryDTO dto);

    /**
     * 查询订单详情
     * @param orderNo 订单编号
     * @return 订单详情VO
     */
    OrderDetailVO getOrderDetail(String orderNo);

    /**
     * 取消订单
     * @param orderNo 订单编号
     * @param userId 用户ID
     * @param reason 取消原因
     */
    void cancelOrder(String orderNo, Long userId, String reason);

    /**
     * 确认收货
     * @param orderNo 订单编号
     * @param userId 用户ID
     */
    void confirmReceipt(String orderNo, Long userId);

    /**
     * 支付订单
     * @param orderNo 订单编号
     * @param userId 用户ID
     * @param paymentMethod 支付方式
     */
    void payOrder(String orderNo, Long userId, String paymentMethod);

    /**
     * 查询订单状态（用于订单追踪页面）
     * @param orderNo 订单编号
     * @return 订单状态VO
     */
    OrderStatusVO getOrderStatus(String orderNo);

    /**
     * 管理后台订单列表（不分用户）
     * @param currentPage 当前页码
     * @param pageSize 每页大小
     * @param orderNo 订单编号筛选
     * @param orderStatus 订单状态筛选
     * @return 分页结果
     */
    PageResult<OrderVO> listAdminOrders(int currentPage, int pageSize, String orderNo, Integer orderStatus);

    /**
     * 商家确认接单（状态：待确认 → 制作中）
     * @param orderNo 订单编号
     */
    void merchantConfirmOrder(String orderNo);

    /**
     * 商家出餐完成（状态：制作中 → 待取餐，触发骑手端新订单通知）
     * @param orderNo 订单编号
     */
    void merchantReadyForPickup(String orderNo);
}
