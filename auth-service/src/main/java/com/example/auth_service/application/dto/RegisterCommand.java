package com.example.auth_service.application.dto;

public record RegisterCommand(
        String username,
        String email,
        String password,
        String firstName,
        String lastName
) {}
