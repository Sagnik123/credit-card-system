package com.creditcard.gateway.filter;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Validates scopes and roles for authorization.
 * Supports both scope-based and role-based authorization.
 */
@Component
public class ScopeValidator {

    /**
     * Validates if the request has the required scope.
     * Checks both 'scope' claim and 'authorities' claim (roles).
     * 
     * @param scopes List of scopes from JWT
     * @param roles List of roles/authorities from JWT
     * @param requiredScope Required scope for the route
     * @return true if authorized, false otherwise
     */
    public boolean hasRequiredScope(List<String> scopes, List<String> roles, String requiredScope) {
        if (scopes == null && roles == null) {
            return false;
        }

        // Check direct scope match
        if (scopes != null && scopes.contains(requiredScope)) {
            return true;
        }

        // Check role-based authorization (admin role can access all scopes)
        if (roles != null) {
            if (roles.contains("ROLE_ADMIN") || roles.contains("admin")) {
                return true;
            }
            // Check if role matches the required scope pattern
            // e.g., role "card_admin" grants access to "card:*" scopes
            if (requiredScope.startsWith("card:") && roles.stream()
                    .anyMatch(role -> role.contains("card") && role.contains("admin"))) {
                return true;
            }
        }

        // Wildcard scope matching (e.g., "card:*" matches "card:authorize")
        if (scopes != null) {
            String scopePrefix = requiredScope.substring(0, requiredScope.indexOf(':') + 1) + "*";
            if (scopes.contains(scopePrefix)) {
                return true;
            }
        }

        return false;
    }
}
