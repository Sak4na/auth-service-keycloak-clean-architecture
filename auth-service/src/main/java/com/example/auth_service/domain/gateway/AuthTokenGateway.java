package com.example.auth_service.domain.gateway;

public interface AuthTokenGateway {

    LoginTokenResult login(String usernameOrEmail, String password);
    LoginTokenResult exchangeAuthorizationCode(String code, String redirectUri);
    LoginTokenResult refresh(String refreshToken);
    void logout(String refreshToken);

}
