package com.example.auth_service.application.service;

import com.example.auth_service.domain.gateway.AuthTokenGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LogoutService {
    private final AuthTokenGateway authTokenGateway;

    public void logout(String refreshToken) {
        authTokenGateway.logout(refreshToken);
    }
}
