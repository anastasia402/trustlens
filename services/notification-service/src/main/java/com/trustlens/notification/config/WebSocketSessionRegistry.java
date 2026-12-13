package com.trustlens.notification.config;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketSessionRegistry {

    private final Map<String, Instant> sessions =
        new ConcurrentHashMap<>();

    @EventListener
    public void onConnected(SessionConnectedEvent event) {

        var headers = StompHeaderAccessor.wrap(
            event.getMessage()
        );

        String sessionId = headers.getSessionId();

        if (sessionId != null
            && event.getUser()
            instanceof JwtAuthenticationToken authentication) {

            Instant expiresAt =
                authentication.getToken().getExpiresAt();

            if (expiresAt != null) {
                sessions.put(sessionId, expiresAt);
            }
        }
    }

    @EventListener
    public void onDisconnected(SessionDisconnectEvent event) {
        sessions.remove(event.getSessionId());
    }

    public boolean isValid(String sessionId) {

        if (sessionId == null) {
            return false;
        }

        Instant expiresAt = sessions.get(sessionId);

        return expiresAt != null
            && expiresAt.isAfter(Instant.now());
    }
}
