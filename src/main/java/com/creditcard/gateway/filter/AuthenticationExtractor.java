package com.creditcard.gateway.filter;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Utility component for extracting authentication information from JWT tokens.
 */
@Component
public class AuthenticationExtractor {

    public Mono<String> extractMerchantId(Jwt jwt) {
        String merchantId = jwt.getClaimAsString("merchant_id");
        return merchantId != null ? Mono.just(merchantId) : Mono.empty();
    }

    public Mono<String> extractUserId(Jwt jwt) {
        String userId = jwt.getSubject();
        return userId != null ? Mono.just(userId) : Mono.empty();
    }
}
