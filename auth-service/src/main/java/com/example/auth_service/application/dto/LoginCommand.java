package com.example.auth_service.application.dto;

public record LoginCommand(
        String email,
        String password
) {}
