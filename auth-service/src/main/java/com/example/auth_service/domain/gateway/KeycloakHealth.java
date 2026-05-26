package com.example.auth_service.domain.gateway;

public record KeycloakHealth(
        boolean serverReachable,
        boolean adminLoginOk,
        String message,
        String detail
) {
    public static KeycloakHealth ok() {
        return new KeycloakHealth(true, true, "OK", null);
    }

    public static KeycloakHealth adminUnauthorized(String detail) {
        return new KeycloakHealth(true, false, "Admin login failed", detail);
    }

    public static KeycloakHealth unreachable(String message) {
        return new KeycloakHealth(false, false, message, null);
    }

    public static KeycloakHealth error(String message) {
        return new KeycloakHealth(false, false, message, null);
    }
}
