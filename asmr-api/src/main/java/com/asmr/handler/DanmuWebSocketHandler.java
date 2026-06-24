package com.asmr.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 弹幕 WebSocket 处理器
 * 使用 ConcurrentHashMap 管理 videoId 到 session 列表的映射
 * 实现弹幕实时广播
 *
 * @author asmr-team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DanmuWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;

    /** videoId 到 WebSocket Session 列表的映射(线程安全) */
    private final Map<Long, List<WebSocketSession>> videoSessions = new ConcurrentHashMap<>();

    /**
     * 连接建立后处理
     * 从 URI 中解析 videoId, 将 session 加入对应房间
     *
     * @param session WebSocket 会话
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long videoId = extractVideoId(session);
        if (videoId == null) {
            log.warn("WebSocket连接缺少videoId参数, 关闭连接: sessionId={}", session.getId());
            closeSession(session);
            return;
        }

        // 将 session 加入对应视频的房间
        videoSessions.computeIfAbsent(videoId, k -> new CopyOnWriteArrayList<>()).add(session);
        log.info("WebSocket连接建立: videoId={}, sessionId={}, 当前房间人数={}",
                videoId, session.getId(), videoSessions.get(videoId).size());
    }

    /**
     * 处理文本消息
     * 解析弹幕消息并广播给同房间的所有用户
     *
     * @param session WebSocket 会话
     * @param message 文本消息
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        Long videoId = extractVideoId(session);
        if (videoId == null) {
            log.warn("收到消息但无法解析videoId: sessionId={}", session.getId());
            return;
        }

        String payload = message.getPayload();
        log.debug("收到弹幕消息: videoId={}, payload={}", videoId, payload);

        // 广播给同房间的所有用户
        broadcastDanmu(videoId, payload);
    }

    /**
     * 连接关闭后处理
     * 从房间中移除 session
     *
     * @param session WebSocket 会话
     * @param status  关闭状态
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long videoId = extractVideoId(session);
        if (videoId == null) {
            return;
        }

        List<WebSocketSession> sessions = videoSessions.get(videoId);
        if (sessions != null) {
            sessions.remove(session);
            // 如果房间为空, 移除房间
            if (sessions.isEmpty()) {
                videoSessions.remove(videoId);
            }
            log.info("WebSocket连接关闭: videoId={}, sessionId={}, 剩余房间人数={}",
                    videoId, session.getId(), sessions.size());
        }
    }

    /**
     * 广播弹幕消息给同房间的所有用户
     *
     * @param videoId 视频ID
     * @param message 弹幕消息
     */
    private void broadcastDanmu(Long videoId, String message) {
        List<WebSocketSession> sessions = videoSessions.get(videoId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                try {
                    synchronized (session) {
                        session.sendMessage(new TextMessage(message));
                    }
                } catch (IOException e) {
                    log.error("广播弹幕失败: videoId={}, sessionId={}", videoId, session.getId(), e);
                }
            }
        }
    }

    /**
     * 从 WebSocket Session 的 URI 中解析 videoId
     * URI 格式: /danmu/{videoId}
     *
     * @param session WebSocket 会话
     * @return videoId, 解析失败返回 null
     */
    private Long extractVideoId(WebSocketSession session) {
        try {
            String path = session.getUri().getPath();
            // 路径格式: /danmu/{videoId}
            String[] parts = path.split("/");
            if (parts.length > 0) {
                return Long.parseLong(parts[parts.length - 1]);
            }
        } catch (Exception e) {
            log.warn("解析videoId失败: uri={}", session.getUri(), e);
        }
        return null;
    }

    /**
     * 关闭 WebSocket 会话
     *
     * @param session WebSocket 会话
     */
    private void closeSession(WebSocketSession session) {
        try {
            session.close(CloseStatus.BAD_DATA);
        } catch (IOException e) {
            log.error("关闭WebSocket会话失败", e);
        }
    }
}
