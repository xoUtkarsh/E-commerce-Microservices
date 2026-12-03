package com.ecommerce.user.services;

import com.ecommerce.user.dto.UserRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

    public KeyCloakAdminService(
            RestTemplate restTemplate,
            @Value("${keycloak.admin.server-url}") String serverUrl,
            @Value("${keycloak.admin.realm}") String realm,
            @Value("${keycloak.admin.client-id}") String clientId,
            @Value("${keycloak.admin.client-secret}") String clientSecret) {
        this.restTemplate = restTemplate;
        this.serverUrl = serverUrl.replaceAll("/+$", "");
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    /** Requires a confidential Keycloak client with Service Accounts enabled. */
    public String getAdminAccessToken() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("grant_type", "client_credentials");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(params, headers);

        String url = serverUrl + "/realms/" + realm + "/protocol/openid-connect/token";
        ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
        Object token = response.getBody() == null ? null : response.getBody().get("access_token");
        if (!(token instanceof String accessToken) || accessToken.isBlank()) {
            throw new IllegalStateException("Keycloak did not provide an admin access token");
        }
        return accessToken;
    }

    public String createUser(String token, UserRequest userRequest) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        Map<String, Object> credentials = Map.of(
                "type", "password",
                "value", userRequest.getPassword(),
                "temporary", false);

        Map<String, Object> userPayload = Map.of(
                "username", userRequest.getUserName(),
                "email", userRequest.getEmail(),
                "enabled", true,
                "firstName", userRequest.getFirstName(),
                "lastName", userRequest.getLastName(),
                "credentials", List.of(credentials));

        String url = serverUrl + "/admin/realms/" + realm + "/users";
        ResponseEntity<String> response = restTemplate.postForEntity(
                url, new HttpEntity<>(userPayload, headers), String.class);

        if (response.getStatusCode() != HttpStatus.CREATED) {
            throw new IllegalStateException("Keycloak user creation failed");
        }
        URI location = response.getHeaders().getLocation();
        if (location == null || location.getPath() == null) {
            throw new IllegalStateException("Keycloak did not return the created user location");
        }
        String path = location.getPath();
        String id = path.substring(path.lastIndexOf('/') + 1);
        if (id.isBlank()) {
            throw new IllegalStateException("Keycloak returned an invalid user location");
        }
        return id;
    }

    /** Best-effort compensation when MongoDB persistence fails. */
    public void deleteUser(String token, String keycloakUserId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        String url = serverUrl + "/admin/realms/" + realm + "/users/" + keycloakUserId;
        restTemplate.exchange(url, HttpMethod.DELETE, new HttpEntity<Void>(headers), Void.class);
    }
}
