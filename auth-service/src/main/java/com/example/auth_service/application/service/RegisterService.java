package com.example.auth_service.application.service;

import com.example.auth_service.application.dto.RegisterCommand;
import com.example.auth_service.application.dto.RegisterResult;
import com.example.auth_service.application.exception.KeycloakConflictException;
import com.example.auth_service.domain.entity.User;
import com.example.auth_service.domain.gateway.KeycloakCreateUserCommand;
import com.example.auth_service.domain.gateway.KeycloakGateway;
import com.example.auth_service.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegisterService {
    private final KeycloakGateway keycloakGateway;
    private final UserRepository userRepository;

    @Value("${keycloak.default-role:}")
    private String defaultRole;

    public RegisterResult register(RegisterCommand cmd) {
        if (keycloakGateway.findByUsername(cmd.username()).isPresent()) {
            throw new KeycloakConflictException("Username already exists");
        }

        if (keycloakGateway.findByEmail(cmd.email()).isPresent()) {
            throw new KeycloakConflictException("Email already exists");
        }

        // optional: check duplicate in DB
        if (userRepository.findByEmail(cmd.email()).isPresent()) {
            throw new KeycloakConflictException("Email already exists");
        }
        String keycloakId = keycloakGateway.createUser(
                new KeycloakCreateUserCommand(
                        cmd.username(),
                        cmd.email(),
                        cmd.password(),
                        cmd.firstName(),
                        cmd.lastName(),
                        true,
                        false
                )
        );
        if (defaultRole != null && !defaultRole.isBlank()) {
            keycloakGateway.assignRealmRole(keycloakId, defaultRole);
        }
        User user = User.builder()
                .keycloakId(keycloakId)
                .username(cmd.username())
                .email(cmd.email())
                .firstName(cmd.firstName())
                .lastName(cmd.lastName())
                .status("pending")
                .build();
        userRepository.save(user);
        return new RegisterResult(
                user.getKeycloakId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getStatus()
        );
    }
}
