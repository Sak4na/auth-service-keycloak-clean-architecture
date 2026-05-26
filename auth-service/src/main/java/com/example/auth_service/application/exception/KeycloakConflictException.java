package com.example.auth_service.application.exception;

public class KeycloakConflictException extends KeycloakException {
    public KeycloakConflictException(String message) {
        super(message);
    }
}
