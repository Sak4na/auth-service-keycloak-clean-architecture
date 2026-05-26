package com.example.auth_service.infrastructure.keycloak.adapter;

import com.example.auth_service.application.exception.KeycloakException;
import com.example.auth_service.application.exception.KeycloakUnauthorizedException;
import com.example.auth_service.domain.gateway.KeycloakCreateUserCommand;
import com.example.auth_service.domain.gateway.KeycloakGateway;
import com.example.auth_service.domain.gateway.KeycloakHealth;
import com.example.auth_service.domain.gateway.KeycloakUpdateUserCommand;
import com.example.auth_service.domain.gateway.KeycloakUserResult;
import com.example.auth_service.domain.gateway.KeycloakAdminApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Primary
@Component
@RequiredArgsConstructor
public class KeycloakRestGatewayAdapter implements KeycloakGateway {

    private final KeycloakAdminApiClient adminApiClient;

    private RuntimeException mapRestError(RestClientResponseException e) {
        int status = e.getStatusCode().value();
        if (status == 401 || status == 403) {
            return new KeycloakUnauthorizedException("Keycloak admin unauthorized");
        }
        return new KeycloakException("Keycloak error: HTTP " + status, e);
    }

    @Override
    public String createUser(KeycloakCreateUserCommand cmd) {
        try {
            return adminApiClient.createUser(Map.of(
                    "username", cmd.username(),
                    "email", cmd.email(),
                    "firstName", cmd.firstName(),
                    "lastName", cmd.lastName(),
                    "enabled", cmd.enabled(),
                    "emailVerified", cmd.emailVerified(),
                    "credentials", List.of(Map.of(
                            "type", "password",
                            "value", cmd.password(),
                            "temporary", false
                    ))
            ));
        } catch (RestClientResponseException e) {
            throw mapRestError(e);
        }
    }

    @Override
    public Optional<KeycloakUserResult> findById(String keycloakId) {
        try {
            Map user = adminApiClient.getUserById(keycloakId);
            if (user == null) {
                return Optional.empty();
            }
            List<String> roles = getUserRoles(keycloakId);
            return Optional.of(mapUser(user, roles));
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                return Optional.empty();
            }
            throw mapRestError(e);
        }
    }

    @Override
    public Optional<KeycloakUserResult> findByUsername(String username) {
        try {
            List users = adminApiClient.getUsersByUsername(username);
            if (users == null || users.isEmpty()) {
                return Optional.empty();
            }
            Map user = (Map) users.get(0);
            String id = user.get("id").toString();
            return Optional.of(mapUser(user, getUserRoles(id)));
        } catch (RestClientResponseException e) {
            throw mapRestError(e);
        }
    }

    @Override
    public Optional<KeycloakUserResult> findByEmail(String email) {
        try {
            List users = adminApiClient.getUsersByEmail(email);
            if (users == null || users.isEmpty()) {
                return Optional.empty();
            }
            Map user = (Map) users.get(0);
            String id = user.get("id").toString();
            return Optional.of(mapUser(user, getUserRoles(id)));
        } catch (RestClientResponseException e) {
            throw mapRestError(e);
        }
    }

    @Override
    public List<KeycloakUserResult> findAll() {
        try {
            List users = adminApiClient.getAllUsers();
            if (users == null) {
                return List.of();
            }
            List<KeycloakUserResult> results = new ArrayList<>();
            for (Object obj : users) {
                Map user = (Map) obj;
                String id = user.get("id").toString();
                results.add(mapUser(user, getUserRoles(id)));
            }
            return results;
        } catch (RestClientResponseException e) {
            throw mapRestError(e);
        }
    }

    @Override
    public void updateUser(String keycloakId, KeycloakUpdateUserCommand cmd) {
        try {
            Map<String, Object> body = new java.util.HashMap<>();
            if (cmd.firstName() != null) body.put("firstName", cmd.firstName());
            if (cmd.lastName() != null) body.put("lastName", cmd.lastName());
            if (cmd.email() != null) body.put("email", cmd.email());
            if (cmd.enabled() != null) body.put("enabled", cmd.enabled());
            adminApiClient.updateUser(keycloakId, body);
        } catch (RestClientResponseException e) {
            throw mapRestError(e);
        }
    }

    @Override
    public void resetPassword(String keycloakId, String newPassword) {
        try {
            adminApiClient.resetPassword(keycloakId, Map.of(
                    "type", "password",
                    "value", newPassword,
                    "temporary", false
            ));
        } catch (RestClientResponseException e) {
            throw mapRestError(e);
        }
    }

    @Override
    public void setEnabled(String keycloakId, boolean enabled) {
        try {
            adminApiClient.updateUser(keycloakId, Map.of("enabled", enabled));
        } catch (RestClientResponseException e) {
            throw mapRestError(e);
        }
    }

    @Override
    public void deleteUser(String keycloakId) {
        try {
            adminApiClient.deleteUser(keycloakId);
        } catch (RestClientResponseException e) {
            throw mapRestError(e);
        }
    }

    @Override
    public void assignRealmRole(String keycloakId, String roleName) {
        try {
            Map role = adminApiClient.getRealmRole(roleName);
            adminApiClient.addRealmRoleMapping(keycloakId, List.of(role));
        } catch (RestClientResponseException e) {
            throw mapRestError(e);
        }
    }

    @Override
    public void removeRealmRole(String keycloakId, String roleName) {
        try {
            Map role = adminApiClient.getRealmRole(roleName);
            adminApiClient.removeRealmRoleMapping(keycloakId, List.of(role));
        } catch (RestClientResponseException e) {
            throw mapRestError(e);
        }
    }

    @Override
    public List<String> getUserRoles(String keycloakId) {
        try {
            List roles = adminApiClient.getUserRealmRoles(keycloakId);
            if (roles == null) {
                return List.of();
            }
            List<String> names = new ArrayList<>();
            for (Object obj : roles) {
                Map role = (Map) obj;
                Object name = role.get("name");
                if (name != null) {
                    names.add(name.toString());
                }
            }
            return names;
        } catch (RestClientResponseException e) {
            throw mapRestError(e);
        }
    }

    @Override
    public KeycloakHealth checkHealth() {
        try {
            adminApiClient.getAllUsers();
            return KeycloakHealth.ok();
        } catch (KeycloakUnauthorizedException e) {
            return KeycloakHealth.adminUnauthorized("Keycloak admin unauthorized");
        } catch (Exception e) {
            return KeycloakHealth.error("Keycloak error");
        }
    }

    private KeycloakUserResult mapUser(Map user, List<String> roles) {
        String id = value(user.get("id"));
        String username = value(user.get("username"));
        String email = value(user.get("email"));
        String firstName = value(user.get("firstName"));
        String lastName = value(user.get("lastName"));
        boolean enabled = Boolean.TRUE.equals(user.get("enabled"));
        boolean emailVerified = Boolean.TRUE.equals(user.get("emailVerified"));
        return new KeycloakUserResult(id, username, email, firstName, lastName, enabled, emailVerified, roles);
    }

    private String value(Object obj) {
        return obj == null ? null : obj.toString();
    }
}
