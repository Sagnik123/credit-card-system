package com.creditcard.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Production-ready Spring Cloud Gateway Application
 * 
 * Features:
 * - OAuth2/JWT Resource Server authentication
 * - Spring Cloud Gateway routing
 * - Actuator health endpoints
 * - Structured JSON logging (production)
 * - Reactive, non-blocking architecture
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
