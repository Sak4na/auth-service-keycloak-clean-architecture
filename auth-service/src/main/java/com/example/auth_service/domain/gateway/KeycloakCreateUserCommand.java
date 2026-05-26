package com.example.auth_service.domain.gateway;

public record KeycloakCreateUserCommand(
        String username,
        String email,
        String password,
        String firstName,
        String lastName,
        boolean enabled,           // default true
        boolean emailVerified      // default true
) {
    // factory method – กรณีใช้ค่า default
    public static KeycloakCreateUserCommand of(
            String username, String email, String password,
            String firstName, String lastName) {
        return new KeycloakCreateUserCommand(
                username, email, password, firstName, lastName, true, true
        );
    }
}