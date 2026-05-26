package com.example.auth_service.controller.auth.Dto.Response;

import com.example.auth_service.application.dto.RegisterResult;

public record RegisterResponse(
        String id,
        String username,
        String email,
        String firstName,
        String lastName,
        String status
) {
    public static RegisterResponse from(RegisterResult result) {
        return new RegisterResponse(
                result.id(),
                result.username(),
                result.email(),
                result.firstName(),
                result.lastName(),
                result.status()
        );
    }
}
