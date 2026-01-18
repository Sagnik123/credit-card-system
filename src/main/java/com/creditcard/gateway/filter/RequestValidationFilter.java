package com.creditcard.gateway.filter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.HttpMessageReader;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.HandlerStrategies;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Request Validation Filter
 * Validates request body against JSON schemas before forwarding to downstream services.
 * Uses schema per route pattern for type safety.
 */
@Slf4j
@Component
public class RequestValidationFilter implements GlobalFilter, Ordered {

    @Autowired
    private ResourceLoader resourceLoader;

    @Value("${validation.enabled:true}")
    private boolean validationEnabled;

    @Value("${validation.schema-path:classpath:schemas/}")
    private String schemaPath;

    @Value("${validation.strict-mode:true}")
    private boolean strictMode;

    private final Map<String, JsonSchema> schemaCache = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JsonSchemaFactory schemaFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
    
    private final List<HttpMessageReader<?>> messageReaders = HandlerStrategies
            .withDefaults()
            .messageReaders();

    @PostConstruct
    public void init() {
        if (!validationEnabled) {
            log.info("Request validation is disabled");
            return;
        }
        
        // Pre-load common schemas
        loadSchema("authorize-request.json");
        loadSchema("settlement-request.json");
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!validationEnabled) {
            return chain.filter(exchange);
        }

        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        
        // Only validate POST/PUT/PATCH requests with JSON body
        if (!isMethodWithBody(request.getMethod().name()) || 
            !MediaType.APPLICATION_JSON.isCompatibleWith(request.getHeaders().getContentType())) {
            return chain.filter(exchange);
        }

        // Determine schema based on route
        String schemaName = determineSchemaName(path);
        if (schemaName == null) {
            if (strictMode) {
                log.warn("No schema mapping for path: {}", path);
                exchange.getResponse().setStatusCode(HttpStatus.BAD_REQUEST);
                return exchange.getResponse().setComplete();
            }
            return chain.filter(exchange);
        }

        return ServerRequest.create(exchange, messageReaders)
                .bodyToMono(String.class)
                .flatMap(body -> {
                    try {
                        validateRequest(body, schemaName, path);
                        return chain.filter(exchange);
                    } catch (Exception e) {
                        log.error("Validation failed for path {}: {}", path, e.getMessage());
                        exchange.getResponse().setStatusCode(HttpStatus.BAD_REQUEST);
                        exchange.getResponse().getHeaders().add("X-Validation-Error", e.getMessage());
                        return exchange.getResponse().setComplete();
                    }
                })
                .switchIfEmpty(chain.filter(exchange))
                .onErrorResume(Exception.class, e -> {
                    log.error("Validation error: {}", e.getMessage(), e);
                    exchange.getResponse().setStatusCode(HttpStatus.BAD_REQUEST);
                    return exchange.getResponse().setComplete();
                });
    }

    private boolean isMethodWithBody(String method) {
        return "POST".equalsIgnoreCase(method) || 
               "PUT".equalsIgnoreCase(method) || 
               "PATCH".equalsIgnoreCase(method);
    }

    private String determineSchemaName(String path) {
        if (path.contains("/authorize")) {
            return "authorize-request.json";
        } else if (path.contains("/settlement")) {
            return "settlement-request.json";
        }
        return null;
    }

    private void validateRequest(String body, String schemaName, String path) throws Exception {
        JsonSchema schema = getSchema(schemaName);
        if (schema == null) {
            log.warn("Schema not found: {}", schemaName);
            if (strictMode) {
                throw new IllegalArgumentException("Schema not found: " + schemaName);
            }
            return;
        }

        JsonNode jsonNode = objectMapper.readTree(body);
        Set<ValidationMessage> errors = schema.validate(jsonNode);
        
        if (!errors.isEmpty()) {
            String errorMessage = "Validation failed: " + String.join(", ", 
                    errors.stream().map(ValidationMessage::getMessage).toList());
            throw new IllegalArgumentException(errorMessage);
        }
        
        log.debug("Request validated successfully for path: {}", path);
    }

    private JsonSchema getSchema(String schemaName) {
        return schemaCache.computeIfAbsent(schemaName, name -> {
            try {
                return loadSchema(name);
            } catch (Exception e) {
                log.error("Failed to load schema: {}", name, e);
                return null;
            }
        });
    }

    private JsonSchema loadSchema(String schemaName) {
        try {
            Resource resource = resourceLoader.getResource(schemaPath + schemaName);
            if (!resource.exists()) {
                log.warn("Schema file not found: {}", schemaName);
                return null;
            }

            try (InputStream inputStream = resource.getInputStream()) {
                JsonNode schemaNode = objectMapper.readTree(inputStream);
                return schemaFactory.getSchema(schemaNode);
            }
        } catch (Exception e) {
            log.error("Error loading schema {}: {}", schemaName, e.getMessage(), e);
            return null;
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 3;
    }
}
