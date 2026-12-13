package com.trustlens.notification.config;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;

@Component
public class WebSocketOutboundInterceptor
    implements ChannelInterceptor {

    private final WebSocketSessionRegistry sessionRegistry;

    public WebSocketOutboundInterceptor(
        WebSocketSessionRegistry sessionRegistry
    ) {
        this.sessionRegistry = sessionRegistry;
    }

    @Override
    public Message<?> preSend(
        Message<?> message,
        MessageChannel channel
    ) {
        var headers = SimpMessageHeaderAccessor.wrap(message);

        if (headers.getMessageType() != SimpMessageType.MESSAGE) {
            return message;
        }

        if (!sessionRegistry.isValid(headers.getSessionId())) {
            return null;
        }

        return message;
    }
}
