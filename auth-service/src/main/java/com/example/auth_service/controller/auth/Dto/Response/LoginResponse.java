package com.example.auth_service.controller.auth.Dto.Response;

import com.example.auth_service.application.dto.LoginResult;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        String idToken,
        long expiresIn,
        String tokenType
) {
    public static LoginResponse from(LoginResult result) {
        return new LoginResponse(
                result.accessToken(),
                result.refreshToken(),
                result.idToken(),
                result.expiresIn(),
                result.tokenType()
        );
    }
}
