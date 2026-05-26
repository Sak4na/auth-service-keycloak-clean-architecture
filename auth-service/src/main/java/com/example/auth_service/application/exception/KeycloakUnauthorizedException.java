package com.example.auth_service.application.exception;

public class KeycloakUnauthorizedException extends KeycloakException {
    public KeycloakUnauthorizedException(String message) {
        super(message);
    }
}
