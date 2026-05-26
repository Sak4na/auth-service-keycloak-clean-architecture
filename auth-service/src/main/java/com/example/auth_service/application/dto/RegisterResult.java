package com.example.auth_service.application.dto;

public record RegisterResult(
        String id,
        String username,
        String email,
        String firstName,
        String lastName,
        String status
) {}
