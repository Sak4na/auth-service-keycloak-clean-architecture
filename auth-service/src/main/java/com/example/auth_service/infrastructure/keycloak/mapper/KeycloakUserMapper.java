package com.example.auth_service.infrastructure.keycloak.mapper;

import com.example.auth_service.domain.entity.User;
import com.example.auth_service.domain.gateway.KeycloakCreateUserCommand;
import com.example.auth_service.domain.gateway.KeycloakUserResult;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class KeycloakUserMapper {

    public UserRepresentation toRepresentation(KeycloakCreateUserCommand cmd) {
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(cmd.password());
        credential.setTemporary(false);

        UserRepresentation rep = new UserRepresentation();
        rep.setUsername(cmd.username());
        rep.setEmail(cmd.email());
        rep.setFirstName(cmd.firstName());
        rep.setLastName(cmd.lastName());
        rep.setEnabled(cmd.enabled());
        rep.setEmailVerified(cmd.emailVerified());
        rep.setCredentials(List.of(credential));

        return rep;
    }

    public KeycloakUserResult toResult(UserRepresentation rep, List<String> roles) {
        return new KeycloakUserResult(
                rep.getId(),
                rep.getUsername(),
                rep.getEmail(),
                rep.getFirstName(),
                rep.getLastName(),
                Boolean.TRUE.equals(rep.isEnabled()),
                Boolean.TRUE.equals(rep.isEmailVerified()),
                roles
        );
    }

    public User toDomain(UserRepresentation rep) {
        return User.builder()
                .keycloakId(rep.getId())
                .username(rep.getUsername())
                .email(rep.getEmail())
                .firstName(rep.getFirstName())
                .lastName(rep.getLastName())
                .status("active")
                .build();
    }
}
