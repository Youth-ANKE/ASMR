package com.asmr.config;

import com.asmr.handler.DanmuWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket 配置
 * 注册弹幕 WebSocket 处理器, 路径为 /danmu/**
 *
 * @author asmr-team
 */
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final DanmuWebSocketHandler danmuWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 注册弹幕 WebSocket 处理器, 路径 /danmu/**
        registry.addHandler(danmuWebSocketHandler, "/danmu/**")
                // 允许所有来源(开发环境)
                .setAllowedOriginPatterns("*");
    }
}
