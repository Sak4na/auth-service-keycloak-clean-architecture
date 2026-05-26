package com.example.auth_service.domain.gateway;

import java.util.List;
import java.util.Map;

public interface KeycloakAdminApiClient {

    String createUser(Map<String, Object> body);

    Map getUserById(String userId);

    List getUsersByUsername(String username);

    List getUsersByEmail(String email);

    List getAllUsers();

    void updateUser(String userId, Map<String, Object> body);

    void resetPassword(String userId, Map<String, Object> body);

    void deleteUser(String userId);

    Map getRealmRole(String roleName);

    void addRealmRoleMapping(String userId, List<Map> roles);

    void removeRealmRoleMapping(String userId, List<Map> roles);

    List getUserRealmRoles(String userId);
}
