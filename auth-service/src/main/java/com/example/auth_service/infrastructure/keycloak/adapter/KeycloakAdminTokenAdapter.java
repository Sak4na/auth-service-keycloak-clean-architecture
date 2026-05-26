package com.example.auth_service.infrastructure.keycloak.adapter;

import com.example.auth_service.domain.gateway.AdminTokenGateway;
import com.example.auth_service.domain.gateway.KeycloakAdminToken;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class KeycloakAdminTokenAdapter implements AdminTokenGateway {

    @Value("${keycloak.base-url}")
    private String baseUrl;

    @Value("${keycloak.admin-realm:master}")
    private String adminRealm;

    @Value("${keycloak.admin-client-id:admin-cli}")
    private String adminClientId;

    @Value("${keycloak.admin-client-secret:}")
    private String adminClientSecret;

    @Value("${keycloak.username:}")
    private String adminUsername;

    @Value("${keycloak.password:}")
    private String adminPassword;

    @Override
    public KeycloakAdminToken getAdminToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", adminClientId);
        if (adminClientSecret != null && !adminClientSecret.isBlank()) {
            form.add("client_secret", adminClientSecret);
        }
        form.add("username", adminUsername);
        form.add("password", adminPassword);

        Map body = RestClient.create()
                .post()
                .uri(baseUrl + "/realms/" + adminRealm + "/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(Map.class);

        String accessToken = body.get("access_token").toString();
        Number expiresIn = (Number) body.getOrDefault("expires_in", 0);
        String tokenType = body.getOrDefault("token_type", "Bearer").toString();

        return new KeycloakAdminToken(accessToken, expiresIn.longValue(), tokenType);
    }
}
