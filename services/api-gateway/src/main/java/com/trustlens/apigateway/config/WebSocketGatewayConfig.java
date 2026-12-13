package com.trustlens.apigateway.config;

import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.WebsocketRoutingFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class WebSocketGatewayConfig {

    @Bean
    public SmartInitializingSingleton configureWebSocketOrigins(
        WebsocketRoutingFilter websocketRoutingFilter,
        @Value("${FRONTEND_ORIGIN:http://localhost:4200}")
        String frontendOrigin
    ) {
        return () -> websocketRoutingFilter.setAllowedOrigins(
            List.of(
                frontendOrigin,
                "http://localhost:8080"
            )
        );
    }
}
