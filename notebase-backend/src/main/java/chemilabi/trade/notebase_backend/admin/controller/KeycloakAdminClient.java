package chemilabi.trade.notebase_backend.admin.controller;

import chemilabi.trade.notebase_backend.admin.dto.KeycloakRoleDto;
import chemilabi.trade.notebase_backend.admin.dto.KeycloakUserDto;
import chemilabi.trade.notebase_backend.exception.UserNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class KeycloakAdminClient {

    private final RestClient restClient;
    private final String realm;
    private final String clientId;
    private final String clientSecret;

    private volatile String cachedToken;
    private volatile Instant tokenExpiresAt = Instant.EPOCH;

    public KeycloakAdminClient(
            @Value("${keycloak.server-url}") String serverUrl,
            @Value("${keycloak.realm}") String realm,
            @Value("${keycloak.admin.client-id}") String clientId,
            @Value("${keycloak.admin.client-secret}") String clientSecret
    ) {
        String cleanUrl = serverUrl.replaceAll("/+$", "");
        this.restClient = RestClient.builder()
                .baseUrl(cleanUrl)
                .build();
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public KeycloakRoleDto getRealmRole(String roleName) {
        return restClient.get()
                .uri("/admin/realms/{realm}/roles/{roleName}", realm, roleName)
                .headers(h -> h.setBearerAuth(getAccessToken()))
                .retrieve()
                .body(KeycloakRoleDto.class);
    }

    public List<KeycloakUserDto> findUsersByEmail(String email) {
        KeycloakUserDto[] users = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/admin/realms/{realm}/users")
                        .queryParam("email", email)
                        .queryParam("exact", true)
                        .build(realm))
                .headers(h -> h.setBearerAuth(getAccessToken()))
                .retrieve()
                .body(KeycloakUserDto[].class);
        return users == null ? List.of() : List.of(users);
    }

    public List<KeycloakUserDto> getUsersWithRealmRole(String roleName) {
        KeycloakUserDto[] users = restClient.get()
                .uri("/admin/realms/{realm}/roles/{roleName}/users", realm, roleName)
                .headers(h -> h.setBearerAuth(getAccessToken()))
                .retrieve()
                .body(KeycloakUserDto[].class);
        return users == null ? List.of() : List.of(users);
    }

    public List<KeycloakRoleDto> getUserRealmRoles(String userId) {
        KeycloakRoleDto[] roles = restClient.get()
                .uri("/admin/realms/{realm}/users/{userId}/role-mappings/realm", realm, userId)
                .headers(h -> h.setBearerAuth(getAccessToken()))
                .retrieve()
                .body(KeycloakRoleDto[].class);
        return roles == null ? List.of() : List.of(roles);
    }

    public void addRealmRoleToUser(String userId, KeycloakRoleDto role) {
        restClient.post()
                .uri("/admin/realms/{realm}/users/{userId}/role-mappings/realm", realm, userId)
                .headers(h -> h.setBearerAuth(getAccessToken()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(role))
                .retrieve()
                .toBodilessEntity();
    }

    public void removeRealmRoleFromUser(String userId, KeycloakRoleDto role) {
        restClient.method(HttpMethod.DELETE)
                .uri("/admin/realms/{realm}/users/{userId}/role-mappings/realm", realm, userId)
                .headers(h -> h.setBearerAuth(getAccessToken()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(role))
                .retrieve()
                .toBodilessEntity();
    }

    private synchronized String getAccessToken() {
        Instant now = Instant.now();
        if (cachedToken != null && now.isBefore(tokenExpiresAt.minusSeconds(15))) {
            return cachedToken;
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);

        Map<?, ?> response = restClient.post()
                .uri("/realms/{realm}/protocol/openid-connect/token", realm)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(Map.class);

        String token = (String) Objects.requireNonNull(response).get("access_token");
        Number expiresIn = (Number) response.get("expires_in");
        long seconds = expiresIn != null ? expiresIn.longValue() : 300L;

        this.cachedToken = token;
        this.tokenExpiresAt = now.plusSeconds(seconds);
        return token;
    }

    public KeycloakUserDto getUserById(String userId) {
        return restClient.get()
                .uri("/admin/realms/{realm}/users/{userId}", realm, userId)
                .headers(h -> h.setBearerAuth(getAccessToken()))
                .retrieve()
                .body(KeycloakUserDto.class);
    }

    public void setUserEnabled(String userId, boolean enabled) {
        KeycloakUserDto existing = getUserById(userId);
        if (existing == null) {
            throw new IllegalStateException("Keycloak user not found: " + userId);
        }

        KeycloakUserDto updated = new KeycloakUserDto(
                existing.id(),
                existing.username(),
                existing.email(),
                enabled
        );

        restClient.put()
                .uri("/admin/realms/{realm}/users/{userId}", realm, userId)
                .headers(h -> h.setBearerAuth(getAccessToken()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(updated)
                .retrieve()
                .toBodilessEntity();
    }

    public void logoutUser(String userId) {
        restClient.post()
                .uri("/admin/realms/{realm}/users/{userId}/logout", realm, userId)
                .headers(h -> h.setBearerAuth(getAccessToken()))
                .retrieve()
                .toBodilessEntity();
    }

    public void deleteUser(String userId) {
        try {
            restClient.delete()
                    .uri("/admin/realms/{realm}/users/{userId}", realm, userId)
                    .headers(h -> h.setBearerAuth(getAccessToken()))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound ignored) {
            throw new UserNotFoundException("user not found: " + userId);
        }
    }
}
