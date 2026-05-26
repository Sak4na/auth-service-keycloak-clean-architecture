package com.example.auth_service.domain.gateway;


import java.util.List;

public record KeycloakUserResult(
        String keycloakId,
        String username,
        String email,
        String firstName,
        String lastName,
        boolean enabled,
        boolean emailVerified,
        List<String> roles
) {}