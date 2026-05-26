package com.example.auth_service.domain.gateway;

public record KeycloakUpdateUserCommand(
        String firstName,
        String lastName,
        String email,
        Boolean enabled       // null = ไม่แก้
) {}
