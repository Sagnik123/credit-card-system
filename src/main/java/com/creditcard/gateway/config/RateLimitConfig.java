package com.creditcard.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.reactive.ServerHttpRequest;
import reactor.core.publisher.Mono;

/**
 * Rate limiting configuration.
 * Uses merchant ID from JWT token or request header for per-merchant rate limiting.
 */
@Configuration
public class RateLimitConfig {

    @Value("${gateway.rate-limit.enabled:true}")
    private boolean rateLimitEnabled;

    /**
     * Key resolver for rate limiting based on merchant ID.
     * Falls back to client IP if merchant ID is not available.
     */
    @Bean
    public KeyResolver merchantKeyResolver() {
        return exchange -> {
            ServerHttpRequest request = exchange.getRequest();
            
            // Primary: Use merchant ID from header (set by JwtAuthenticationFilter)
            String merchantId = request.getHeaders().getFirst("X-Merchant-Id");
            if (merchantId != null && !merchantId.isEmpty()) {
                return Mono.just("merchant:" + merchantId);
            }

            // Fallback: Use client IP for non-authenticated requests
            String clientIp = getClientIp(request);
            return Mono.just("ip:" + clientIp);
        };
    }

    private String getClientIp(ServerHttpRequest request) {
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeaders().getFirst("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddress() != null 
                ? request.getRemoteAddress().getAddress().getHostAddress() 
                : "unknown";
    }
}
