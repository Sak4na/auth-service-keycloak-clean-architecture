package com.example.auth_service.application.service;

import com.example.auth_service.application.dto.KeycloakStatusResult;
import com.example.auth_service.domain.gateway.KeycloakGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KeycloakStatusService {

    private final KeycloakGateway keycloakGateway;

    public KeycloakStatusResult check() {
        return KeycloakStatusResult.from(keycloakGateway.checkHealth());
    }
}
