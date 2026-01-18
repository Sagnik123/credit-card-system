package com.creditcard.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * JWT Authentication Filter
 * Validates JWT tokens and extracts authentication context.
 * Stateless - validates each request independently.
 */
@Slf4j
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // Skip authentication for public endpoints
        if (path.startsWith("/actuator/health") || path.startsWith("/actuator/info")) {
            return chain.filter(exchange);
        }

        // Check route metadata for auth requirement
        Route route = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
        
        if (route != null) {
            Object requiresAuthObj = route.getMetadata().get("requires-auth");
            Boolean requiresAuth = requiresAuthObj instanceof Boolean ? (Boolean) requiresAuthObj : null;
            if (requiresAuth != null && !requiresAuth) {
                return chain.filter(exchange);
            }
        }

        // Extract merchant info from authenticated JWT (validated by Spring Security)
        return ReactiveSecurityContextHolder.getContext()
                .cast(SecurityContext.class)
                .map(SecurityContext::getAuthentication)
                .filter(Authentication::isAuthenticated)
                .cast(JwtAuthenticationToken.class)
                .flatMap(jwtAuth -> {
                    var jwt = jwtAuth.getToken();
                    log.debug("Authenticated request for principal: {}", jwt.getSubject());
                    
                    // Extract merchant ID from JWT claims and add to headers
                    String merchantId = jwt.getClaimAsString("merchant_id");
                    ServerHttpRequest.Builder requestBuilder = request.mutate();
                    
                    if (merchantId != null) {
                        requestBuilder.header("X-Merchant-Id", merchantId);
                    }
                    
                    // Add request ID for tracing
                    requestBuilder.header("X-Request-Id", generateRequestId());
                    requestBuilder.header("X-User-Id", jwt.getSubject());
                    
                    return chain.filter(exchange.mutate().request(requestBuilder.build()).build());
                })
                .switchIfEmpty(Mono.defer(() -> {
                    // If no auth context and route requires auth, let Spring Security handle it
                    // This allows proper 401 responses with WWW-Authenticate header
                    return chain.filter(exchange);
                }))
                .onErrorResume(Exception.class, e -> {
                    log.error("Authentication error: {}", e.getMessage(), e);
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                });
    }

    private String generateRequestId() {
        return java.util.UUID.randomUUID().toString();
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }
}
