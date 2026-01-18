package com.creditcard.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Authorization Filter
 * Validates scopes and roles from JWT tokens against route requirements.
 * Enforces least privilege principle.
 */
@Slf4j
@Component
public class AuthorizationFilter implements GlobalFilter, Ordered {

    @Autowired
    private ScopeValidator scopeValidator;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        Route route = exchange.getAttribute(org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
        if (route == null) {
            return chain.filter(exchange);
        }

        // Check if route requires authentication
        Object requiresAuthObj = route.getMetadata().get("requires-auth");
        Boolean requiresAuth = requiresAuthObj instanceof Boolean ? (Boolean) requiresAuthObj : null;
        if (requiresAuth == null || !requiresAuth) {
            return chain.filter(exchange);
        }

        Object requiredScopeObj = route.getMetadata().get("required-scope");
        String requiredScope = requiredScopeObj instanceof String ? (String) requiredScopeObj : null;
        if (requiredScope == null || requiredScope.isEmpty()) {
            log.warn("Route {} requires auth but no scope specified", route.getId());
            return chain.filter(exchange);
        }

        return ReactiveSecurityContextHolder.getContext()
                .cast(SecurityContext.class)
                .map(SecurityContext::getAuthentication)
                .cast(JwtAuthenticationToken.class)
                .flatMap(jwtAuth -> {
                    Jwt jwt = jwtAuth.getToken();
                    List<String> scopes = jwt.getClaimAsStringList("scope");
                    List<String> roles = jwt.getClaimAsStringList("authorities");

                    if (scopeValidator.hasRequiredScope(scopes, roles, requiredScope)) {
                        log.debug("Authorized request: scope={}, required={}", scopes, requiredScope);
                        return chain.filter(exchange);
                    } else {
                        log.warn("Unauthorized request: scopes={}, roles={}, required={}", 
                                scopes, roles, requiredScope);
                        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                        return exchange.getResponse().setComplete();
                    }
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("No authentication context for authorized route");
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                }))
                .onErrorResume(Exception.class, e -> {
                    log.error("Authorization error: {}", e.getMessage(), e);
                    exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                    return exchange.getResponse().setComplete();
                });
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 2;
    }
}
