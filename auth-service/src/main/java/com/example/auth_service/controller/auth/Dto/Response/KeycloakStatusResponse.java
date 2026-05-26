package com.example.auth_service.controller.auth.Dto.Response;

import com.example.auth_service.application.dto.KeycloakStatusResult;

public record KeycloakStatusResponse(
        boolean serverReachable,
        boolean adminLoginOk,
        String message,
        String detail
) {
    public static KeycloakStatusResponse from(KeycloakStatusResult result) {
        return new KeycloakStatusResponse(
                result.serverReachable(),
                result.adminLoginOk(),
                result.message(),
                result.detail()
        );
    }
}
