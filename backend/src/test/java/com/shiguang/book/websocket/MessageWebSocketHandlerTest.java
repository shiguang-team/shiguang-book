package com.shiguang.book.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shiguang.book.service.TokenBlacklistService;
import com.shiguang.book.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MessageWebSocketHandlerTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    private MessageWebSocketHandler handler;

    @BeforeEach
    void setUp() {
        handler = new MessageWebSocketHandler(jwtUtil, tokenBlacklistService, new ObjectMapper());
    }

    @Test
    void testRejectsMissingOrBlacklistedToken() throws Exception {
        WebSocketSession noTokenSession = mock(WebSocketSession.class);
        when(noTokenSession.getUri()).thenReturn(new URI("ws://localhost/api/ws/messages"));
        handler.afterConnectionEstablished(noTokenSession);
        verify(noTokenSession).close(any(CloseStatus.class));

        WebSocketSession blacklistedSession = mock(WebSocketSession.class);
        when(blacklistedSession.getUri()).thenReturn(new URI("ws://localhost/api/ws/messages?token=bad"));
        when(tokenBlacklistService.isBlacklisted("bad")).thenReturn(true);
        handler.afterConnectionEstablished(blacklistedSession);
        verify(blacklistedSession).close(any(CloseStatus.class));
    }

    @Test
    void testConnectPushAndDisconnectLifecycle() throws Exception {
        WebSocketSession session = mock(WebSocketSession.class);
        Map<String, Object> attrs = new HashMap<>();
        when(session.getUri()).thenReturn(new URI("ws://localhost/api/ws/messages?token=good-jwt"));
        when(session.getAttributes()).thenReturn(attrs);
        when(session.getId()).thenReturn("s-1");
        when(session.isOpen()).thenReturn(true);
        when(tokenBlacklistService.isBlacklisted("good-jwt")).thenReturn(false);
        when(jwtUtil.parse("good-jwt")).thenReturn(42L);

        handler.afterConnectionEstablished(session);
        assertEquals(1, handler.onlineSessionCount(42L));

        handler.pushUnreadUpdate(42L, 3L, "你好请问在吗");
        ArgumentCaptor<TextMessage> captor = ArgumentCaptor.forClass(TextMessage.class);
        verify(session).sendMessage(captor.capture());
        assertTrue(captor.getValue().getPayload().contains("\"unreadCount\":3"));

        handler.afterConnectionClosed(session, CloseStatus.NORMAL);
        assertEquals(0, handler.onlineSessionCount(42L));
    }
}