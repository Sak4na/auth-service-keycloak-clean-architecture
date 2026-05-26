package com.example.auth_service.application.service;

import com.example.auth_service.application.dto.LoginCommand;
import com.example.auth_service.application.dto.LoginResult;
import com.example.auth_service.domain.gateway.AuthTokenGateway;
import com.example.auth_service.domain.gateway.LoginTokenResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginService {

    private final AuthTokenGateway authTokenGateway;

    public LoginResult login(LoginCommand command) {
        LoginTokenResult token = authTokenGateway.login(command.email(), command.password());
        return new LoginResult(
                token.accessToken(),
                token.refreshToken(),
                token.idToken(),
                token.expiresIn(),
                token.tokenType()
        );
    }

}
