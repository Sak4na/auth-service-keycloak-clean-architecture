package com.example.auth_service.application.dto;

import com.example.auth_service.domain.gateway.KeycloakHealth;

public record KeycloakStatusResult(
        boolean serverReachable,
        boolean adminLoginOk,
        String message,
        String detail
) {
    public static KeycloakStatusResult from(KeycloakHealth health) {
        return new KeycloakStatusResult(
                health.serverReachable(),
                health.adminLoginOk(),
                health.message(),
                health.detail()
        );
    }
}
