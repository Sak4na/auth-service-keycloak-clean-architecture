package com.example.auth_service.infrastructure.keycloak.client;

import com.example.auth_service.domain.gateway.AdminTokenGateway;
import com.example.auth_service.domain.gateway.KeycloakAdminApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class KeycloakAdminRestClient implements KeycloakAdminApiClient {

    private final AdminTokenGateway adminTokenGateway;

    @Value("${keycloak.base-url}")
    private String baseUrl;

    @Value("${keycloak.realm}")
    private String realm;

    private RestClient client() {
        return RestClient.create();
    }

    private String adminToken() {
        return adminTokenGateway.getAdminToken().accessToken();
    }

    @Override
    public String createUser(Map<String, Object> body) {
        var response = client().post()
                .uri(baseUrl + "/admin/realms/{realm}/users", realm)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();

        String location = response.getHeaders().getLocation().toString();
        return location.substring(location.lastIndexOf("/") + 1);
    }

    @Override
    public Map getUserById(String userId) {
        return client().get()
                .uri(baseUrl + "/admin/realms/{realm}/users/{id}", realm, userId)
                .header("Authorization", "Bearer " + adminToken())
                .retrieve()
                .body(Map.class);
    }

    @Override
    public List getUsersByUsername(String username) {
        return client().get()
                .uri(baseUrl + "/admin/realms/{realm}/users?username={username}&exact=true", realm, username)
                .header("Authorization", "Bearer " + adminToken())
                .retrieve()
                .body(List.class);
    }

    @Override
    public List getUsersByEmail(String email) {
        return client().get()
                .uri(baseUrl + "/admin/realms/{realm}/users?email={email}&exact=true", realm, email)
                .header("Authorization", "Bearer " + adminToken())
                .retrieve()
                .body(List.class);
    }

    @Override
    public List getAllUsers() {
        return client().get()
                .uri(baseUrl + "/admin/realms/{realm}/users", realm)
                .header("Authorization", "Bearer " + adminToken())
                .retrieve()
                .body(List.class);
    }

    @Override
    public void updateUser(String userId, Map<String, Object> body) {
        client().put()
                .uri(baseUrl + "/admin/realms/{realm}/users/{id}", realm, userId)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public void resetPassword(String userId, Map<String, Object> body) {
        client().put()
                .uri(baseUrl + "/admin/realms/{realm}/users/{id}/reset-password", realm, userId)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public void deleteUser(String userId) {
        client().delete()
                .uri(baseUrl + "/admin/realms/{realm}/users/{id}", realm, userId)
                .header("Authorization", "Bearer " + adminToken())
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public Map getRealmRole(String roleName) {
        return client().get()
                .uri(baseUrl + "/admin/realms/{realm}/roles/{role}", realm, roleName)
                .header("Authorization", "Bearer " + adminToken())
                .retrieve()
                .body(Map.class);
    }

    @Override
    public void addRealmRoleMapping(String userId, List<Map> roles) {
        client().post()
                .uri(baseUrl + "/admin/realms/{realm}/users/{id}/role-mappings/realm", realm, userId)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(roles)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public void removeRealmRoleMapping(String userId, List<Map> roles) {
        client().method(org.springframework.http.HttpMethod.DELETE)
                .uri(baseUrl + "/admin/realms/{realm}/users/{id}/role-mappings/realm", realm, userId)
                .header("Authorization", "Bearer " + adminToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(roles)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public List getUserRealmRoles(String userId) {
        return client().get()
                .uri(baseUrl + "/admin/realms/{realm}/users/{id}/role-mappings/realm", realm, userId)
                .header("Authorization", "Bearer " + adminToken())
                .retrieve()
                .body(List.class);
    }
}
