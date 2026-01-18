# Credit Card API Gateway

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Cloud Gateway](https://img.shields.io/badge/Spring%20Cloud%20Gateway-2023.0.0-blue.svg)](https://spring.io/projects/spring-cloud-gateway)

Production-grade API Gateway for high-throughput credit card authorization system built with Spring Cloud Gateway.

**Repository**: [https://github.com/Sagnik123/credit-card-system](https://github.com/Sagnik123/credit-card-system)

## Architecture Overview

### Responsibilities

1. **Authentication** - OAuth 2.0 / JWT token validation
2. **Authorization** - Scope and role-based access control
3. **Rate Limiting** - Per-merchant rate limiting using Redis
4. **Request Validation** - JSON schema validation before forwarding
5. **Request Routing** - Forward authorized requests to downstream services
6. **Stateless Design** - Horizontally scalable, no session state

### Technology Stack

- **Java 17** - Modern Java features
- **Spring Boot 3.2** - Application framework
- **Spring Cloud Gateway** - Reactive API Gateway
- **Spring Security OAuth2** - JWT validation
- **Redis** - Distributed rate limiting
- **JSON Schema** - Request validation

### Security Design

- **Stateless Authentication**: Each request is independently validated using JWT tokens
- **OAuth2 Resource Server**: Validates JWTs using JWK Set URI or Issuer URI
- **Scope-based Authorization**: Enforces required scopes per route
- **Role-based Fallback**: Admin roles can access all scopes
- **No Session State**: Fully stateless for horizontal scalability

### Filter Chain Order

1. **JwtAuthenticationFilter** (Order: HIGHEST_PRECEDENCE + 1)
   - Extracts merchant ID from validated JWT
   - Adds X-Merchant-Id, X-Request-Id headers
   - Works with Spring Security's OAuth2 Resource Server

2. **AuthorizationFilter** (Order: HIGHEST_PRECEDENCE + 2)
   - Validates scopes/roles against route requirements
   - Returns 403 Forbidden if unauthorized

3. **RequestValidationFilter** (Order: HIGHEST_PRECEDENCE + 3)
   - Validates request body against JSON schemas
   - Returns 400 Bad Request on validation failure

4. **Rate Limiting** (Built-in RequestRateLimiter)
   - Per-merchant rate limiting using Redis
   - Configurable per route

### Rate Limiting Strategy

- **Key Resolution**: Merchant ID from JWT claims (falls back to client IP)
- **Storage**: Redis for distributed rate limiting across instances
- **Algorithm**: Token bucket (replenish rate + burst capacity)
- **Configuration**: Per-route configuration with defaults

### Request Validation

- **JSON Schema**: Validates request bodies against schemas
- **Schema Mapping**: Route-based schema selection
- **Strict Mode**: Configurable strict validation
- **Caching**: Schema caching for performance

## Configuration

### Environment Variables

```bash
# JWT Configuration
JWT.ISSUER_URI=http://auth-server:9000
JWT.JWK_SET_URI=http://auth-server:9000/.well-known/jwks.json

# Redis Configuration
REDIS.HOST=localhost
REDIS.PORT=6379
REDIS.PASSWORD=

# Downstream Services
DOWNSTREAM.AUTHORIZATION_SERVICE=http://authorization-service:8081
DOWNSTREAM.SETTLEMENT_SERVICE=http://settlement-service:8082
```

### Route Configuration

Routes are configured in `application.yml` with:
- **Predicates**: Path matching
- **Filters**: Rate limiting, validation
- **Metadata**: Auth requirements, required scopes

Example route:
```yaml
routes:
  - id: authorization-service
    uri: http://localhost:8081
    predicates:
      - Path=/api/v1/authorize/**
    filters:
      - name: RequestRateLimiter
        args:
          redis-rate-limiter.replenishRate: 1000
          redis-rate-limiter.burstCapacity: 2000
    metadata:
      requires-auth: true
      required-scope: "card:authorize"
```

### JWT Claims Expected

- `merchant_id` - Merchant identifier (required for rate limiting)
- `scope` - Array of scopes (e.g., ["card:authorize", "card:settle"])
- `authorities` - Array of roles (e.g., ["ROLE_ADMIN"])
- `sub` - Subject (user ID)

## Building & Running

### Prerequisites

- Java 17+
- Maven 3.6+
- Redis (for rate limiting)
- OAuth2 Authorization Server (for JWT issuance)

### Build

```bash
mvn clean package
```

### Run

```bash
java -jar target/api-gateway-1.0.0.jar
```

### Docker (Example)

```dockerfile
FROM openjdk:17-jre-slim
COPY target/api-gateway-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## API Endpoints

### Authorization Service
- **POST** `/api/v1/authorize`
  - Scope: `card:authorize`
  - Rate Limit: 1000 req/sec (configurable)

### Settlement Service
- **POST** `/api/v1/settlement`
  - Scope: `card:settle`
  - Rate Limit: 500 req/sec (configurable)

### Health Check
- **GET** `/actuator/health` - Public endpoint

## Production Considerations

### Performance

- **Reactive Architecture**: Non-blocking I/O using WebFlux
- **Schema Caching**: JSON schemas cached in memory
- **Connection Pooling**: Redis connection pooling
- **Stateless**: No session overhead

### Scalability

- **Horizontal Scaling**: Stateless design allows multiple instances
- **Shared Rate Limiting**: Redis enables consistent rate limits across instances
- **Load Balancing**: Use load balancer in front of gateway instances

### Monitoring

- **Actuator Endpoints**: `/actuator/metrics`, `/actuator/prometheus`
- **Gateway Metrics**: Request counts, response times, errors
- **Logging**: Structured logging with request IDs

### Security Best Practices

1. **JWT Validation**: Always validate JWT signatures using JWK Set
2. **HTTPS**: Use TLS in production
3. **Rate Limiting**: Configure appropriate limits per merchant tier
4. **Schema Validation**: Enable strict mode in production
5. **Headers**: Forward minimal headers to downstream services
6. **CORS**: Configure CORS appropriately for your frontend

### High Availability

- **Multiple Instances**: Deploy behind load balancer
- **Redis Cluster**: Use Redis cluster for rate limiting
- **Health Checks**: Configure load balancer health checks
- **Circuit Breakers**: Consider adding circuit breakers for downstream services

## Development

### Project Structure

```
src/main/java/com/creditcard/gateway/
├── ApiGatewayApplication.java
├── config/
│   ├── SecurityConfig.java
│   ├── ReactiveJwtDecoderConfig.java
│   └── RateLimitConfig.java
├── filter/
│   ├── JwtAuthenticationFilter.java
│   ├── AuthorizationFilter.java
│   ├── RequestValidationFilter.java
│   ├── ScopeValidator.java
│   └── AuthenticationExtractor.java
└── util/
    └── RouteMetadataHelper.java
```

### Testing

```bash
mvn test
```

### Schema Location

JSON schemas are located in `src/main/resources/schemas/`:
- `authorize-request.json`
- `settlement-request.json`

## Documentation

- [Git Branch Strategy](docs/GIT_STRATEGY.md) - Branching conventions and workflow
- [Commit Message Conventions](docs/COMMIT_CONVENTIONS.md) - Commit message guidelines
- [Initial Commit Checklist](docs/INITIAL_COMMIT_CHECKLIST.md) - Pre-commit verification checklist

## Contributing

1. Follow the [Git Branch Strategy](docs/GIT_STRATEGY.md)
2. Use [Commit Message Conventions](docs/COMMIT_CONVENTIONS.md)
3. Create pull requests targeting `develop` branch
4. Ensure all tests pass before submitting

## License

Proprietary - Credit Card Authorization System
