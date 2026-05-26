package com.example.auth_service.domain.gateway;

public record LoginTokenResult(
        String accessToken,
        String refreshToken,
        String idToken,
        long expiresIn,
        String tokenType
) {}
