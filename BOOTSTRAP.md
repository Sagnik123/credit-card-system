# Spring Cloud Gateway - Bootstrap Guide

Production-ready Spring Cloud Gateway application bootstrap with all core requirements.

## ✅ Requirements Met

- ✅ **Java 17** - Configured in `pom.xml`
- ✅ **Maven** - Maven build system with Spring Boot parent
- ✅ **Spring Boot 3.2.0** - Latest stable version
- ✅ **Spring Cloud Gateway** - Reactive API Gateway
- ✅ **Spring Security OAuth2 Resource Server** - JWT validation
- ✅ **Actuator** - Health and metrics endpoints enabled
- ✅ **Structured Logging** - JSON logging for production, console for dev
- ✅ **Health Endpoints** - `/actuator/health` configured

## Project Structure

```
credit-card-system/
├── pom.xml                                    # Maven dependencies
├── src/main/
│   ├── java/com/creditcard/gateway/
│   │   └── ApiGatewayApplication.java        # Main application class
│   └── resources/
│       ├── application.yml                   # Main configuration
│       ├── application-prod.yml              # Production profile
│       └── logback-spring.xml               # Structured logging config
└── BOOTSTRAP.md                              # This file
```

## Quick Start

### 1. Build the Project

```bash
mvn clean package
```

### 2. Run Locally

```bash
# Development (console logging)
java -jar target/api-gateway-1.0.0.jar

# Production (JSON logging)
java -jar -Dspring.profiles.active=prod target/api-gateway-1.0.0.jar
```

### 3. Verify Health Endpoint

```bash
curl http://localhost:8080/actuator/health
```

Expected response:
```json
{
  "status": "UP"
}
```

## Configuration

### Core Dependencies (`pom.xml`)

- `spring-cloud-starter-gateway` - API Gateway
- `spring-boot-starter-oauth2-resource-server` - JWT validation
- `spring-boot-starter-actuator` - Health/metrics endpoints
- `logstash-logback-encoder` - JSON structured logging

### Application Configuration (`application.yml`)

**Server:**
- Port: 8080
- Application name: `api-gateway`

**Gateway:**
- CORS enabled
- Routes configured for downstream services

**Security:**
- OAuth2 Resource Server with JWT
- JWT issuer/jwk-set-uri configurable via environment variables

**Actuator:**
- Health, info, metrics, prometheus endpoints exposed
- Health details: `when-authorized`

**Logging:**
- Structured JSON logging in production
- Console logging in development
- Configurable log levels per package

## Environment Variables

```bash
# JWT Configuration
JWT.ISSUER_URI=http://auth-server:9000
JWT.JWK_SET_URI=http://auth-server:9000/.well-known/jwks.json

# Downstream Services
DOWNSTREAM.AUTHORIZATION_SERVICE=http://service:8081
```

## Health Endpoints

### Basic Health Check
```bash
GET /actuator/health
```

### Detailed Health (with auth)
```bash
GET /actuator/health
Authorization: Bearer <token>
```

### Metrics (Prometheus)
```bash
GET /actuator/prometheus
```

## Logging

### Development Mode (Console)
```
2024-01-15 10:30:45.123 [reactor-http-nio-2] INFO  c.c.g.ApiGatewayApplication - Application started
```

### Production Mode (JSON)
```json
{
  "timestamp": "2024-01-15T10:30:45.123Z",
  "level": "INFO",
  "service": "api-gateway",
  "logger": "com.creditcard.gateway.ApiGatewayApplication",
  "thread": "main",
  "message": "Application started"
}
```

Set production mode:
```bash
-Dspring.profiles.active=prod
```

## Security

OAuth2 Resource Server is configured to validate JWT tokens. Configure your JWT issuer:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: ${JWT.ISSUER_URI}
          jwk-set-uri: ${JWT.JWK_SET_URI}
```

## Gateway Routes

Example routes are configured in `application.yml`. Add your routes:

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: my-service
          uri: http://localhost:8081
          predicates:
            - Path=/api/**
```

## Next Steps

1. Configure your OAuth2/JWT issuer
2. Add gateway routes for your services
3. Configure rate limiting if needed (Redis)
4. Customize security policies
5. Set up monitoring/alerting for health endpoints

## Verification Checklist

- [x] Java 17 configured
- [x] Maven build successful
- [x] Spring Cloud Gateway dependency
- [x] OAuth2 Resource Server configured
- [x] Actuator endpoints accessible
- [x] Structured logging configured
- [x] Health endpoint responding
