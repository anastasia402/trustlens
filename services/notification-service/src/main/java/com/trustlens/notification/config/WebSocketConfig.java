package com.trustlens.notification.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig
    implements WebSocketMessageBrokerConfigurer {

    private final WebSocketAuthInterceptor authInterceptor;
    private final WebSocketOutboundInterceptor outboundInterceptor;

    public WebSocketConfig(
        WebSocketAuthInterceptor authInterceptor,
        WebSocketOutboundInterceptor outboundInterceptor
    ) {
        this.authInterceptor = authInterceptor;
        this.outboundInterceptor = outboundInterceptor;
    }

    @Override
    public void configureMessageBroker(
        MessageBrokerRegistry registry
    ) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(
        StompEndpointRegistry registry
    ) {
        registry.addEndpoint("/ws/notifications")
            .setAllowedOrigins(
                "http://localhost:4200",
                "http://localhost:8080"
            );
    }

    @Override
    public void configureClientInboundChannel(
        ChannelRegistration registration
    ) {
        registration.interceptors(authInterceptor);
    }

    @Override
    public void configureClientOutboundChannel(
        ChannelRegistration registration
    ) {
        registration.interceptors(outboundInterceptor);
    }
}
