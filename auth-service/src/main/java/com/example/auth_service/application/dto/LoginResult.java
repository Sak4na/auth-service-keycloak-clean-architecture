package com.example.auth_service.application.dto;

public record LoginResult(
        String accessToken,
        String refreshToken,
        String idToken,
        long expiresIn,
        String tokenType
) {}
