package com.example.auth_service.domain.repository;

import com.example.auth_service.domain.entity.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    void save(User user);
    boolean existsById(UUID id);
    boolean existsByEmail(String email);
    Optional<User> findById(UUID id);
    Optional<User> findByKeycloakId(String keycloakId);
    Optional<User> findByEmail(String email);

}
