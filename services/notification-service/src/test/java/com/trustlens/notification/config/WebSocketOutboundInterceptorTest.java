package com.trustlens.notification.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.support.MessageBuilder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WebSocketOutboundInterceptorTest {

    private WebSocketSessionRegistry registry;
    private WebSocketOutboundInterceptor interceptor;
    private MessageChannel channel;

    @BeforeEach
    void setUp() {
        registry = mock(WebSocketSessionRegistry.class);
        interceptor = new WebSocketOutboundInterceptor(registry);
        channel = mock(MessageChannel.class);
    }

    @Test
    void allowsValidSession() {
        when(registry.isValid("session-1")).thenReturn(true);

        Message<?> message = createMessage(
            SimpMessageType.MESSAGE, "session-1"
        );

        assertSame(message, interceptor.preSend(message, channel));
    }

    @Test
    void rejectsExpiredSession() {
        when(registry.isValid("session-1")).thenReturn(false);

        Message<?> message = createMessage(
            SimpMessageType.MESSAGE, "session-1"
        );

        assertNull(interceptor.preSend(message, channel));
    }

    @Test
    void rejectsUnknownSession() {
        Message<?> message = createMessage(
            SimpMessageType.MESSAGE, "unknown"
        );

        assertNull(interceptor.preSend(message, channel));
    }

    @Test
    void allowsControlMessages() {
        Message<?> message = createMessage(
            SimpMessageType.CONNECT_ACK, "session-1"
        );

        assertSame(message, interceptor.preSend(message, channel));

        verifyNoInteractions(registry);
    }

    private Message<?> createMessage(
        SimpMessageType type,
        String sessionId
    ) {
        var headers = SimpMessageHeaderAccessor.create(type);
        headers.setSessionId(sessionId);

        return MessageBuilder.createMessage(
            new byte[0],
            headers.getMessageHeaders()
        );
    }
}
