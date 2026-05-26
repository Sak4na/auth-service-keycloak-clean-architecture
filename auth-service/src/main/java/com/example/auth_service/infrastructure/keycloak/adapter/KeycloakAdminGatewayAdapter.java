package com.example.auth_service.infrastructure.keycloak.adapter;

import com.example.auth_service.application.exception.KeycloakConflictException;
import com.example.auth_service.application.exception.KeycloakException;
import com.example.auth_service.application.exception.KeycloakUnauthorizedException;
import com.example.auth_service.domain.gateway.KeycloakCreateUserCommand;
import com.example.auth_service.domain.gateway.KeycloakGateway;
import com.example.auth_service.domain.gateway.KeycloakHealth;
import com.example.auth_service.domain.gateway.KeycloakUpdateUserCommand;
import com.example.auth_service.domain.gateway.KeycloakUserResult;
import com.example.auth_service.infrastructure.keycloak.mapper.KeycloakUserMapper;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class KeycloakAdminGatewayAdapter implements KeycloakGateway {

    private static final Logger log = LoggerFactory.getLogger(KeycloakAdminGatewayAdapter.class);

    private final Keycloak keycloak;
    private final KeycloakUserMapper mapper;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.admin-realm:master}")
    private String adminRealm;

    @Value("${keycloak.base-url}")
    private String baseUrl;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret:}")
    private String clientSecret;

    @Value("${keycloak.username:}")
    private String adminUsername;

    @Value("${keycloak.password:}")
    private String adminPassword;

    private RealmResource realmResource() {
        return keycloak.realm(realm);
    }

    private UserResource userResource(String keycloakId) {
        return realmResource().users().get(keycloakId);
    }

    @Override
    public String createUser(KeycloakCreateUserCommand cmd) {
        UserRepresentation userRep = mapper.toRepresentation(cmd);

        try (Response response = realmResource().users().create(userRep)) {
            return switch (response.getStatus()) {
                case 201 -> extractKeycloakId(response);
                case 409 -> throw new KeycloakConflictException(
                        "Username or email already exists: " + cmd.username());
                default -> throw new KeycloakException(
                        "Failed to create user, KC status: " + response.getStatus());
            };
        } catch (NotAuthorizedException e) {

            throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
        } catch (ProcessingException e) {
            if (e.getCause() instanceof NotAuthorizedException) {
                throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
            }
            throw new KeycloakException("Keycloak connection error", e);
        } catch (RuntimeException e) {
            throw new KeycloakException("Keycloak error", e);
        }
    }

    @Override
    public Optional<KeycloakUserResult> findById(String keycloakId) {
        try {
            UserRepresentation rep = userResource(keycloakId).toRepresentation();
            List<String> roles = getUserRoles(keycloakId);
            return Optional.of(mapper.toResult(rep, roles));
        } catch (jakarta.ws.rs.NotFoundException e) {
            return Optional.empty();
        } catch (NotAuthorizedException e) {
            throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
        } catch (ProcessingException e) {
            if (e.getCause() instanceof NotAuthorizedException) {
                throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
            }
            throw new KeycloakException("Keycloak connection error", e);
        } catch (RuntimeException e) {
            throw new KeycloakException("Keycloak error", e);
        }
    }

    @Override
    public Optional<KeycloakUserResult> findByUsername(String username) {
        try {
            return realmResource().users().searchByUsername(username, true)
                    .stream()
                    .findFirst()
                    .map(rep -> mapper.toResult(rep, getUserRoles(rep.getId())));
        } catch (NotAuthorizedException e) {
            throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
        } catch (ProcessingException e) {
            if (e.getCause() instanceof NotAuthorizedException) {
                throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
            }
            throw new KeycloakException("Keycloak connection error", e);
        } catch (RuntimeException e) {
            throw new KeycloakException("Keycloak error", e);
        }
    }

    @Override
    public Optional<KeycloakUserResult> findByEmail(String email) {
        try {
            return realmResource().users().searchByEmail(email, true)
                    .stream()
                    .findFirst()
                    .map(rep -> mapper.toResult(rep, getUserRoles(rep.getId())));
        } catch (NotAuthorizedException e) {
            throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
        } catch (ProcessingException e) {
            if (e.getCause() instanceof NotAuthorizedException) {
                throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
            }
            throw new KeycloakException("Keycloak connection error", e);
        } catch (RuntimeException e) {
            throw new KeycloakException("Keycloak error", e);
        }
    }

    @Override
    public List<KeycloakUserResult> findAll() {
        try {
            return realmResource().users().list()
                    .stream()
                    .map(rep -> mapper.toResult(rep, getUserRoles(rep.getId())))
                    .toList();
        } catch (NotAuthorizedException e) {
            throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
        } catch (ProcessingException e) {
            if (e.getCause() instanceof NotAuthorizedException) {
                throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
            }
            throw new KeycloakException("Keycloak connection error", e);
        } catch (RuntimeException e) {
            throw new KeycloakException("Keycloak error", e);
        }
    }

    @Override
    public void updateUser(String keycloakId, KeycloakUpdateUserCommand cmd) {
        try {
            UserRepresentation rep = userResource(keycloakId).toRepresentation();

            if (cmd.firstName() != null) rep.setFirstName(cmd.firstName());
            if (cmd.lastName() != null) rep.setLastName(cmd.lastName());
            if (cmd.email() != null) rep.setEmail(cmd.email());
            if (cmd.enabled() != null) rep.setEnabled(cmd.enabled());

            userResource(keycloakId).update(rep);
        } catch (NotAuthorizedException e) {
            throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
        } catch (ProcessingException e) {
            if (e.getCause() instanceof NotAuthorizedException) {
                throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
            }
            throw new KeycloakException("Keycloak connection error", e);
        } catch (RuntimeException e) {
            throw new KeycloakException("Keycloak error", e);
        }
    }

    @Override
    public void resetPassword(String keycloakId, String newPassword) {
        try {
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(newPassword);
            credential.setTemporary(false);

            userResource(keycloakId).resetPassword(credential);
        } catch (NotAuthorizedException e) {
            throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
        } catch (ProcessingException e) {
            if (e.getCause() instanceof NotAuthorizedException) {
                throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
            }
            throw new KeycloakException("Keycloak connection error", e);
        } catch (RuntimeException e) {
            throw new KeycloakException("Keycloak error", e);
        }
    }

    @Override
    public void setEnabled(String keycloakId, boolean enabled) {
        try {
            UserRepresentation rep = userResource(keycloakId).toRepresentation();
            rep.setEnabled(enabled);
            userResource(keycloakId).update(rep);
        } catch (NotAuthorizedException e) {
            throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
        } catch (ProcessingException e) {
            if (e.getCause() instanceof NotAuthorizedException) {
                throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
            }
            throw new KeycloakException("Keycloak connection error", e);
        } catch (RuntimeException e) {
            throw new KeycloakException("Keycloak error", e);
        }
    }

    @Override
    public void deleteUser(String keycloakId) {
        try {
            userResource(keycloakId).remove();
        } catch (NotAuthorizedException e) {
            throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
        } catch (ProcessingException e) {
            if (e.getCause() instanceof NotAuthorizedException) {
                throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
            }
            throw new KeycloakException("Keycloak connection error", e);
        } catch (RuntimeException e) {
            throw new KeycloakException("Keycloak error", e);
        }
    }

    @Override
    public void assignRealmRole(String keycloakId, String roleName) {
        try {
            RoleRepresentation role = realmResource().roles()
                    .get(roleName)
                    .toRepresentation();

            userResource(keycloakId).roles().realmLevel().add(List.of(role));
        } catch (NotAuthorizedException e) {
            throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
        } catch (ProcessingException e) {
            if (e.getCause() instanceof NotAuthorizedException) {
                throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
            }
            throw new KeycloakException("Keycloak connection error", e);
        } catch (RuntimeException e) {
            throw new KeycloakException("Keycloak error", e);
        }
    }

    @Override
    public void removeRealmRole(String keycloakId, String roleName) {
        try {
            RoleRepresentation role = realmResource().roles()
                    .get(roleName)
                    .toRepresentation();

            userResource(keycloakId).roles().realmLevel().remove(List.of(role));
        } catch (NotAuthorizedException e) {
            throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
        } catch (ProcessingException e) {
            if (e.getCause() instanceof NotAuthorizedException) {
                throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
            }
            throw new KeycloakException("Keycloak connection error", e);
        } catch (RuntimeException e) {
            throw new KeycloakException("Keycloak error", e);
        }
    }

    @Override
    public List<String> getUserRoles(String keycloakId) {
        try {
            return userResource(keycloakId).roles()
                    .realmLevel()
                    .listAll()
                    .stream()
                    .map(RoleRepresentation::getName)
                    .toList();
        } catch (NotAuthorizedException e) {
            throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
        } catch (ProcessingException e) {
            if (e.getCause() instanceof NotAuthorizedException) {
                throw new KeycloakUnauthorizedException("Keycloak admin unauthorized");
            }
            throw new KeycloakException("Keycloak connection error", e);
        } catch (RuntimeException e) {
            throw new KeycloakException("Keycloak error", e);
        }
    }

    @Override
    public KeycloakHealth checkHealth() {
        try {
            keycloak.tokenManager().getAccessToken();
            return KeycloakHealth.ok();
        } catch (NotAuthorizedException e) {
            return KeycloakHealth.adminUnauthorized(fetchTokenErrorDetail());
        } catch (ProcessingException e) {
            return KeycloakHealth.unreachable("Cannot connect to Keycloak");
        } catch (Exception e) {
            return KeycloakHealth.error("Keycloak error");
        }
    }

    private String fetchTokenErrorDetail() {
        try {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("grant_type", "password");
            form.add("client_id", clientId);
            if (clientSecret != null && !clientSecret.isBlank()) {
                form.add("client_secret", clientSecret);
            }
            form.add("username", adminUsername);
            form.add("password", adminPassword);

            RestClient.create()
                    .post()
                    .uri(baseUrl + "/realms/" + adminRealm + "/protocol/openid-connect/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(Map.class);
            return null;
        } catch (RestClientResponseException e) {
            String body = e.getResponseBodyAsString();
            String detail = "HTTP " + e.getStatusCode().value();
            if (body != null && !body.isBlank()) {
                detail += " - " + body;
            }
            return detail;
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    private String extractKeycloakId(Response response) {
        String path = response.getLocation().getPath();
        return path.substring(path.lastIndexOf('/') + 1);
    }
}
