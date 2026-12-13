package com.trustlens.notification.config;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.*;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;

@Component
public class WebSocketAuthInterceptor
    implements ChannelInterceptor {

    private static final Set<String> ALLOWED_ROLES =
        Set.of("ROLE_ADMIN", "ROLE_ANALYST", "ROLE_VIEWER");

    private final JwtDecoder jwtDecoder;
    private final JwtAuthenticationConverter converter;

    public WebSocketAuthInterceptor(
        JwtDecoder jwtDecoder,
        JwtAuthenticationConverter converter
    ) {
        this.jwtDecoder = jwtDecoder;
        this.converter = converter;
    }

    @Override
    public Message<?> preSend(
        Message<?> message,
        MessageChannel channel
    ) {
        StompHeaderAccessor accessor =
            MessageHeaderAccessor.getAccessor(
                message,
                StompHeaderAccessor.class
            );

        if (accessor == null) {
            return message;
        }

        StompCommand command = accessor.getCommand();

        if (command == StompCommand.CONNECT
            || command == StompCommand.STOMP) {

            String authorization =
                accessor.getFirstNativeHeader("Authorization");

            if (authorization == null
                || !authorization.startsWith("Bearer ")) {

                throw new AccessDeniedException(
                    "Missing WebSocket access token"
                );
            }

            Jwt jwt = jwtDecoder.decode(
                authorization.substring(7)
            );

            JwtAuthenticationToken authentication =
                (JwtAuthenticationToken) converter.convert(jwt);

            if (authentication == null
                || authentication.getAuthorities().stream()
                .noneMatch(authority ->
                    ALLOWED_ROLES.contains(
                        authority.getAuthority()
                    )
                )) {

                throw new AccessDeniedException(
                    "WebSocket access denied"
                );
            }

            accessor.setUser(authentication);

        } else if (command == StompCommand.SUBSCRIBE) {

            if (!(accessor.getUser()
                instanceof JwtAuthenticationToken authentication)
                || authentication.getToken().getExpiresAt() == null
                || !authentication.getToken().getExpiresAt()
                .isAfter(Instant.now())) {

                throw new AccessDeniedException(
                    "Authentication required"
                );
            }

            if (!"/topic/notifications"
                .equals(accessor.getDestination())) {

                throw new AccessDeniedException(
                    "Subscription not allowed"
                );
            }

        } else if (command == StompCommand.SEND) {

            throw new AccessDeniedException(
                "Clients cannot publish notifications"
            );

        } else if (command != null
            && command != StompCommand.DISCONNECT
            && command != StompCommand.UNSUBSCRIBE) {

            throw new AccessDeniedException(
                "Unsupported STOMP command"
            );
        }

        return message;
    }
}
