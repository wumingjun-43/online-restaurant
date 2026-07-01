package com.restaurant.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 订单 WebSocket 处理器
 * 负责向客户端推送订单状态变更和新订单通知
 *
 * 推送主题：
 * - /topic/delivery/pending    → 新待配送订单广播（骑手端）
 * - /topic/order/{orderNo}     → 订单状态变更通知（用户端/骑手端）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderWebSocketHandler {

    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 推送新订单到配送端
     * 当用户创建新订单且状态变为"待取餐"(3)时调用
     *
     * @param orderNo 订单编号
     * @param orderData 订单数据（包含商家、金额等信息）
     */
    public void pushNewOrder(String orderNo, Map<String, Object> orderData) {
        String destination = "/topic/delivery/pending";
        try {
            messagingTemplate.convertAndSend(destination, Map.of(
                    "orderNo", orderNo,
                    "data", orderData,
                    "timestamp", System.currentTimeMillis()
            ));
            log.info("推送新订单通知: orderNo={}", orderNo);
        } catch (Exception e) {
            log.error("推送新订单通知失败: orderNo={}", orderNo, e);
        }
    }

    /**
     * 推送订单状态变更
     * 订单状态流转时（商家接单、出餐完成、配送中、已完成等）调用
     *
     * @param orderNo 订单编号
     * @param status  新的订单状态码
     * @param statusText 新的订单状态文本
     */
    public void pushOrderStatus(String orderNo, Integer status, String statusText) {
        String destination = "/topic/order/" + orderNo;
        try {
            messagingTemplate.convertAndSend(destination, Map.of(
                    "orderNo", orderNo,
                    "status", status,
                    "statusText", statusText,
                    "timestamp", System.currentTimeMillis()
            ));
            log.info("推送订单状态变更: orderNo={}, status={}, statusText={}", orderNo, status, statusText);
        } catch (Exception e) {
            log.error("推送订单状态变更失败: orderNo={}", orderNo, e);
        }
    }

    /**
     * 推送骑手位置更新给订单元（用户端查看配送轨迹）
     *
     * @param orderNo 订单编号
     * @param latitude 骑手纬度
     * @param longitude 骑手经度
     */
    public void pushRiderLocation(String orderNo, Double latitude, Double longitude) {
        String destination = "/topic/order/" + orderNo;
        try {
            messagingTemplate.convertAndSend(destination, Map.of(
                    "type", "rider_location",
                    "orderNo", orderNo,
                    "latitude", latitude,
                    "longitude", longitude,
                    "timestamp", System.currentTimeMillis()
            ));
            log.debug("推送骑手位置: orderNo={}, lat={}, lng={}", orderNo, latitude, longitude);
        } catch (Exception e) {
            log.error("推送骑手位置失败: orderNo={}", orderNo, e);
        }
    }
}
