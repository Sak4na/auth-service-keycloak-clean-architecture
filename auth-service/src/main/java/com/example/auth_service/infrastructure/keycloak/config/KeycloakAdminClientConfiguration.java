package com.example.auth_service.infrastructure.keycloak.config;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KeycloakAdminClientConfiguration {

    private static final Logger log = LoggerFactory.getLogger(KeycloakAdminClientConfiguration.class);

    @Bean(destroyMethod = "close")
    public Keycloak keycloakAdmin(
            @Value("${keycloak.base-url}") String baseUrl,
            @Value("${keycloak.realm}") String realm,
            @Value("${keycloak.client-id}") String clientId,
            @Value("${keycloak.client-secret}") String clientSecret,
            @Value("${keycloak.username}") String username,
            @Value("${keycloak.password}") String password
    ) {
        String maskedUser = mask(username);
        String secretInfo = clientSecret != null && !clientSecret.isBlank()
                ? "present(len=" + clientSecret.length() + ")"
                : "missing";
        String msg = "Keycloak admin config: baseUrl=" + baseUrl
                + ", realm=" + realm
                + ", clientId=" + clientId
                + ", clientSecret=" + secretInfo
                + ", username=" + maskedUser;
        System.out.println(msg);
        return KeycloakBuilder.builder()
                .serverUrl(baseUrl)
                .realm(realm)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .username(username)
                .password(password)
                .grantType(OAuth2Constants.PASSWORD)
                .build();
    }

    private static String mask(String value) {
        if (value == null || value.isBlank()) {
            return "<empty>";
        }
        if (value.length() <= 2) {
            return "**";
        }
        return value.substring(0, 2) + "***" + value.substring(value.length() - 1);
    }
}
