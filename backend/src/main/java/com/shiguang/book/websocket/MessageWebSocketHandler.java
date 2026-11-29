package com.shiguang.book.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shiguang.book.service.TokenBlacklistService;
import com.shiguang.book.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 实时站内信 WebSocket 处理器（Beta #33）。
 * 替代 30 秒轮询，在收到新留言或全量已读时实时推送未读角标数。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MessageWebSocketHandler extends TextWebSocketHandler {

    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;
    private final ObjectMapper objectMapper;

    private final ConcurrentHashMap<Long, Set<WebSocketSession>> userSessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String token = extractToken(session);
        if (!StringUtils.hasText(token) || tokenBlacklistService.isBlacklisted(token)) {
            session.close(CloseStatus.POLICY_VIOLATION.withReason("Token 无效或已注销"));
            return;
        }
        Long uid = jwtUtil.parse(token);
        if (uid == null) {
            session.close(CloseStatus.POLICY_VIOLATION.withReason("登录已过期"));
            return;
        }
        session.getAttributes().put("uid", uid);
        userSessions.computeIfAbsent(uid, k -> ConcurrentHashMap.newKeySet()).add(session);
        log.debug("WebSocket 已连接: uid={}, sessionId={}", uid, session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        if ("ping".equalsIgnoreCase(message.getPayload())) {
            synchronized (session) {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage("{\"type\":\"PONG\"}"));
                }
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        removeSession(session);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        removeSession(session);
    }

    public void pushUnreadUpdate(Long userId, long unreadCount, String preview) {
        Set<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("type", "UNREAD_COUNT");
            payload.put("unreadCount", unreadCount);
            if (preview != null) {
                payload.put("preview", preview.length() > 30 ? preview.substring(0, 30) + "..." : preview);
            }
            String json = objectMapper.writeValueAsString(payload);
            for (WebSocketSession s : sessions) {
                if (!s.isOpen()) {
                    sessions.remove(s);
                    continue;
                }
                synchronized (s) {
                    if (s.isOpen()) {
                        s.sendMessage(new TextMessage(json));
                    }
                }
            }
        } catch (Exception e) {
            log.warn("推送 WebSocket 未读消息失败: uid={}", userId, e);
        }
    }

    public int onlineSessionCount(Long userId) {
        Set<WebSocketSession> sessions = userSessions.get(userId);
        return sessions == null ? 0 : sessions.size();
    }

    private void removeSession(WebSocketSession session) {
        Object uidObj = session.getAttributes().get("uid");
        if (uidObj instanceof Long uid) {
            Set<WebSocketSession> sessions = userSessions.get(uid);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    userSessions.remove(uid);
                }
            }
        }
    }

    private String extractToken(WebSocketSession session) {
        URI uri = session.getUri();
        if (uri == null || uri.getQuery() == null) {
            return null;
        }
        for (String pair : uri.getQuery().split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0 && "token".equals(pair.substring(0, idx))) {
                return URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
            }
        }
        return null;
    }
}