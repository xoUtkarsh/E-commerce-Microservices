package com.ecommerce.user.services;

import com.ecommerce.user.dto.UserRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Service
public class KeyCloakAdminService {
    private final RestTemplate restTemplate;
    private final String serverUrl;
    private final String realm;
    private final String clientId;
    private final String clientSecret;

    public KeyCloakAdminService(RestTemplate restTemplate,
            @Value("${keycloak.admin.server-url}") String serverUrl,
            @Value("${keycloak.admin.realm}") String realm,
            @Value("${keycloak.admin.client-id}") String clientId,
            @Value("${keycloak.admin.client-secret:unconfigured}") String clientSecret) {
        this.restTemplate = restTemplate;
        this.serverUrl = serverUrl.replaceAll("/+$", "");
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    /** Use a dedicated Keycloak confidential client with service-account roles. */
    public String getAdminAccessToken() {
        if (clientSecret == null || clientSecret.isBlank() || "unconfigured".equals(clientSecret)) {
            throw new IllegalStateException("Configure KEYCLOAK_ADMIN_CLIENT_SECRET before enabling registration");
        }
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("grant_type", "client_credentials");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        String url = serverUrl + "/realms/" + realm + "/protocol/openid-connect/token";
        ResponseEntity<Map> response = restTemplate.postForEntity(
                url, new HttpEntity<>(params, headers), Map.class);

        Object token = response.getBody() == null ? null : response.getBody().get("access_token");
        if (!(token instanceof String accessToken) || accessToken.isBlank()) {
            throw new IllegalStateException("Keycloak did not provide a service-account token");
        }
        return accessToken;
    }

    public String createUser(String accessToken, UserRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        Map<String, Object> credential = Map.of(
                "type", "password",
                "value", request.getPassword(),
                "temporary", false);
        Map<String, Object> payload = Map.of(
                "username", request.getUserName(),
                "firstName", request.getFirstName(),
                "lastName", request.getLastName(),
                "email", request.getEmail(),
                "enabled", true,
                "credentials", List.of(credential));
        String url = serverUrl + "/admin/realms/" + realm + "/users";
        ResponseEntity<String> response = restTemplate.postForEntity(
                url, new HttpEntity<>(payload, headers), String.class);

        if (response.getStatusCode() != HttpStatus.CREATED) {
            throw new IllegalStateException("Keycloak did not create the user");
        }
        URI location = response.getHeaders().getLocation();
        if (location == null || location.getPath() == null) {
            throw new IllegalStateException("Keycloak did not return the new user's location");
        }
        String path = location.getPath();
        String id = path.substring(path.lastIndexOf('/') + 1);
        if (id.isBlank()) {
            throw new IllegalStateException("Keycloak returned an invalid user id");
        }
        return id;
    }

    /** Best-effort cleanup; retry/reconciliation is required for robust operation. */
    public void deleteUser(String token, String identityId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        restTemplate.exchange(serverUrl + "/admin/realms/" + realm + "/users/" + identityId,
                HttpMethod.DELETE, new HttpEntity<Void>(headers), Void.class);
    }
}
