package com.gateway.filter;


import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class CorrelationIdFilter implements GlobalFilter, Ordered {

    private static final String CORRELATION_ID = "X-Correlation-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String incomingId = exchange.getRequest().getHeaders().getFirst(CORRELATION_ID);

        final String correlationId =
                incomingId != null ? incomingId : UUID.randomUUID().toString();

        // Add to MDC
        MDC.put(CORRELATION_ID, correlationId);

        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(r -> r.header(CORRELATION_ID, correlationId))
                .build();

        return chain.filter(mutatedExchange)
                .doFinally(signalType -> MDC.remove(CORRELATION_ID)); // cleanup
    }

    @Override
    public int getOrder() {
        return -1;
    }
}