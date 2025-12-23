package com.hdfclife.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Component
public class TraceIdFilter implements WebFilter {

    private static final String TRACE_ID = "TRACE_ID";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {

        String traceId = exchange.getRequest()
                .getHeaders()
                .getFirst(TRACE_ID);

        if (traceId == null || traceId.isBlank()) {
            traceId = UUID.randomUUID().toString();

            ServerHttpRequest mutatedRequest = exchange.getRequest()
                    .mutate()
                    .header(TRACE_ID, traceId)
                    .build();

            exchange = exchange.mutate()
                    .request(mutatedRequest)
                    .build();
        }

        return chain.filter(exchange);
    }
}
