package com.example.auth_service.domain.gateway;

import java.util.List;
import java.util.Optional;

public interface KeycloakGateway {

    // ── User Management ───────────────────────────────────────────────

    /** สร้าง user ใหม่ → return keycloak_id */
    String createUser(KeycloakCreateUserCommand cmd);

    /** ดึง user by keycloak_id */
    Optional<KeycloakUserResult> findById(String keycloakId);

    /** ดึง user by username */
    Optional<KeycloakUserResult> findByUsername(String username);

    /** ดึง user by email */
    Optional<KeycloakUserResult> findByEmail(String email);

    /** ดึง user ทั้งหมดใน realm */
    List<KeycloakUserResult> findAll();

    /** อัปเดต profile (ไม่รวม password) */
    void updateUser(String keycloakId, KeycloakUpdateUserCommand cmd);

    /** เปลี่ยน password */
    void resetPassword(String keycloakId, String newPassword);

    /** enable / disable user */
    void setEnabled(String keycloakId, boolean enabled);

    /** ลบ user */
    void deleteUser(String keycloakId);

    // ── Role Management ───────────────────────────────────────────────

    /** assign realm role ให้ user */
    void assignRealmRole(String keycloakId, String roleName);

    /** ถอด realm role จาก user */
    void removeRealmRole(String keycloakId, String roleName);

    /** ดึง roles ของ user */
    List<String> getUserRoles(String keycloakId);

    /** เช็คสถานะการเชื่อมต่อและ admin login */
    KeycloakHealth checkHealth();
}
