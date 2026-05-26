package com.example.auth_service.application.service;

import com.example.auth_service.application.dto.LoginResult;
import com.example.auth_service.domain.gateway.AuthTokenGateway;
import com.example.auth_service.domain.gateway.LoginTokenResult;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class GoogleCallbackService {

    private final AuthTokenGateway authTokenGateway;

    public LoginResult exchangeCode(String code, String redirectUri) {
        LoginTokenResult token = authTokenGateway.exchangeAuthorizationCode(code, redirectUri);
        return new LoginResult(
                token.accessToken(),
                token.refreshToken(),
                token.idToken(),
                token.expiresIn(),
                token.tokenType()
        );
    }
}
