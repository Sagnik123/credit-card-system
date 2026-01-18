package com.creditcard.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;

/**
 * JWT Decoder configuration using Nimbus.
 * Supports both issuer-uri and jwk-set-uri for token validation.
 */
@Configuration
public class ReactiveJwtDecoderConfig {

    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri:}")
    private String jwkSetUri;

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:}")
    private String issuerUri;

    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        // Prefer jwk-set-uri for explicit control, fallback to issuer-uri
        String uri = !jwkSetUri.isEmpty() ? jwkSetUri : 
                     (!issuerUri.isEmpty() ? issuerUri + "/.well-known/jwks.json" : "http://localhost:9000/.well-known/jwks.json");
        
        return NimbusReactiveJwtDecoder.withJwkSetUri(uri)
                .build();
    }
}
