package com.example.auth_service.infrastructure.persistence.repository;

import com.example.auth_service.infrastructure.persistence.entity.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    Optional<UserJpaEntity> findByKeycloakId(String keycloakId);
    Optional<UserJpaEntity> findByEmail(String email);
}