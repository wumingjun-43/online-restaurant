package com.restaurant.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket 配置类
 * 启用 STOMP 协议的 WebSocket 消息代理，用于订单状态实时推送
 * 客户端通过 /ws 端点连接，订阅 /topic 和 /queue 路径的消息
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * 配置消息代理
     * enableSimpleBroker 启用简单内存消息代理，支持 /topic（广播）和 /queue（点对点）
     * setApplicationDestinationPrefixes 设置客户端发送消息的前缀
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic", "/queue");
        registry.setApplicationDestinationPrefixes("/ws");
        registry.setUserDestinationPrefix("/user");
    }

    /**
     * 注册 STOMP 端点
     * /websocket 是客户端连接的 WebSocket 端点
     * withSockJS 提供 SockJS 回退方案，兼容不支持 WebSocket 的浏览器
     * 微信客户端使用 wx.connectSocket 直连，不需要 SockJS
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/websocket")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
