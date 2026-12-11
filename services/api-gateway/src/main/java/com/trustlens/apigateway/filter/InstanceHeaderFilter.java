package com.trustlens.apigateway.filter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class InstanceHeaderFilter implements WebFilter {

    private final String instanceId;

    public InstanceHeaderFilter(
        @Value("${HOSTNAME:local-gateway}") String instanceId
    ) {
        this.instanceId = instanceId;
    }

    @Override
    public Mono<Void> filter(
        ServerWebExchange exchange,
        WebFilterChain chain
    ) {
        exchange.getResponse()
            .getHeaders()
            .set("X-Gateway-Instance", instanceId);

        return chain.filter(exchange);
    }
}
