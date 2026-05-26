package com.example.auth_service.domain.gateway;

public record KeycloakAdminToken(
        String accessToken,
        long expiresIn,
        String tokenType
) {}
