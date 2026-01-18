package com.creditcard.gateway.util;

import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.web.server.ServerWebExchange;

/**
 * Utility class for accessing route metadata from ServerWebExchange.
 */
public class RouteMetadataHelper {

    public static Route getRoute(ServerWebExchange exchange) {
        return exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
    }

    @SuppressWarnings("unchecked")
    public static <T> T getMetadata(ServerWebExchange exchange, String key, Class<T> type) {
        Route route = getRoute(exchange);
        if (route == null) {
            return null;
        }
        Object value = route.getMetadata().get(key);
        if (value == null) {
            return null;
        }
        if (type.isInstance(value)) {
            return (T) value;
        }
        return null;
    }

    public static Boolean requiresAuth(ServerWebExchange exchange) {
        return getMetadata(exchange, "requires-auth", Boolean.class);
    }

    public static String getRequiredScope(ServerWebExchange exchange) {
        return getMetadata(exchange, "required-scope", String.class);
    }
}
