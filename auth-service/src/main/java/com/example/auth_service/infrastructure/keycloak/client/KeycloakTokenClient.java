package com.example.auth_service.infrastructure.keycloak.client;

import com.example.auth_service.application.exception.InvalidCredentialsException;
import com.example.auth_service.application.exception.KeycloakException;
import com.example.auth_service.domain.gateway.AuthTokenGateway;
import com.example.auth_service.domain.gateway.LoginTokenResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

@Component
public class KeycloakTokenClient implements AuthTokenGateway {

    @Value("${keycloak.base-url}")
    private String baseUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret:}")
    private String clientSecret;

    @Value("${keycloak.redirect-uri:}")
    private String defaultRedirectUri;

    @Override
    public LoginTokenResult login(String usernameOrEmail, String password) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", clientId);
        form.add("username", usernameOrEmail);
        form.add("password", password);
        form.add("scope", "openid");

        if (clientSecret != null && !clientSecret.isBlank()) {
            form.add("client_secret", clientSecret);
        }

        try {
            Map body = RestClient.create()
                    .post()
                    .uri(baseUrl + "/realms/" + realm + "/protocol/openid-connect/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(Map.class);

            return new LoginTokenResult(
                    body.get("access_token").toString(),
                    body.get("refresh_token") != null ? body.get("refresh_token").toString() : null,
                    body.get("id_token") != null ? body.get("id_token").toString() : null,
                    ((Number) body.getOrDefault("expires_in", 0)).longValue(),
                    body.getOrDefault("token_type", "Bearer").toString()
            );
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 400 && containsInvalidGrant(e.getResponseBodyAsString())) {
                throw new InvalidCredentialsException("Invalid email or password");
            }
            throw new KeycloakException("Keycloak login failed: HTTP " + e.getStatusCode().value(), e);
        } catch (Exception e) {
            throw new KeycloakException("Keycloak login failed", e);
        }
    }

    @Override
    public LoginTokenResult exchangeAuthorizationCode(String code, String redirectUri) {
        String resolvedRedirectUri = resolveRedirectUri(redirectUri);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("client_id", clientId);
        form.add("code", code);
        form.add("redirect_uri", resolvedRedirectUri);

        if (clientSecret != null && !clientSecret.isBlank()) {
            form.add("client_secret", clientSecret);
        }

        try {
            Map body = RestClient.create()
                    .post()
                    .uri(tokenEndpoint())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(Map.class);

            return toLoginTokenResult(body);
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 400 && containsInvalidGrant(e.getResponseBodyAsString())) {
                throw new InvalidCredentialsException("Invalid authorization code");
            }
            throw new KeycloakException("Keycloak authorization code exchange failed: HTTP " + e.getStatusCode().value(), e);
        } catch (Exception e) {
            throw new KeycloakException("Keycloak authorization code exchange failed", e);
        }
    }

    @Override
    public LoginTokenResult refresh(String refreshToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "refresh_token");
        form.add("client_id", clientId);
        form.add("refresh_token", refreshToken);

        if (clientSecret != null && !clientSecret.isBlank()) {
            form.add("client_secret", clientSecret);
        }

        try {
            Map body = RestClient.create()
                    .post()
                    .uri(baseUrl + "/realms/" + realm + "/protocol/openid-connect/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(Map.class);

            return new LoginTokenResult(
                    body.get("access_token").toString(),
                    body.get("refresh_token") != null ? body.get("refresh_token").toString() : null,
                    body.get("id_token") != null ? body.get("id_token").toString() : null,
                    ((Number) body.getOrDefault("expires_in", 0)).longValue(),
                    body.getOrDefault("token_type", "Bearer").toString()
            );
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 400 && containsInvalidGrant(e.getResponseBodyAsString())) {
                throw new InvalidCredentialsException("Invalid refresh token");
            }
            throw new KeycloakException("Keycloak refresh token failed: HTTP " + e.getStatusCode().value(), e);
        } catch (Exception e) {
            throw new KeycloakException("Keycloak refresh token failed", e);
        }
    }

    @Override
    public void logout(String refreshToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", clientId);
        form.add("refresh_token", refreshToken);

        if (clientSecret != null && !clientSecret.isBlank()) {
            form.add("client_secret", clientSecret);
        }

        try {
            RestClient.create()
                    .post()
                    .uri(baseUrl + "/realms/" + realm + "/protocol/openid-connect/logout")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 400 && containsInvalidGrant(e.getResponseBodyAsString())) {
                throw new InvalidCredentialsException("Invalid refresh token");
            }
            throw new KeycloakException("Keycloak logout failed: HTTP " + e.getStatusCode().value(), e);
        } catch (Exception e) {
            throw new KeycloakException("Keycloak logout failed", e);
        }
    }

    private boolean containsInvalidGrant(String responseBody) {
        return responseBody != null && responseBody.contains("invalid_grant");
    }

    private String resolveRedirectUri(String redirectUri) {
        if (redirectUri != null && !redirectUri.isBlank()) {
            return redirectUri;
        }
        if (defaultRedirectUri != null && !defaultRedirectUri.isBlank()) {
            return defaultRedirectUri;
        }
        throw new IllegalArgumentException("redirectUri is required");
    }

    private String tokenEndpoint() {
        return baseUrl + "/realms/" + realm + "/protocol/openid-connect/token";
    }

    private LoginTokenResult toLoginTokenResult(Map body) {
        return new LoginTokenResult(
                body.get("access_token").toString(),
                body.get("refresh_token") != null ? body.get("refresh_token").toString() : null,
                body.get("id_token") != null ? body.get("id_token").toString() : null,
                ((Number) body.getOrDefault("expires_in", 0)).longValue(),
                body.getOrDefault("token_type", "Bearer").toString()
        );
    }
}
