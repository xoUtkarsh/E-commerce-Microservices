package com.ecommerce.user.services;

import com.ecommerce.user.dto.UserRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class KeyCloakAdminServiceTest {

    private final RestTemplate http = mock(RestTemplate.class);
    private final KeyCloakAdminService service = new KeyCloakAdminService(
            http, "http://localhost:8443/", "ecom-app", "ecommerce-admin-service", "secret");

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void requestsServiceAccountTokenFromCorrectRealmUrl() {
        when(http.postForEntity(
                eq("http://localhost:8443/realms/ecom-app/protocol/openid-connect/token"),
                any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.ok((Map) Map.of("access_token", "test-token")));

        assertEquals("test-token", service.getAdminAccessToken());
        var request = org.mockito.ArgumentCaptor.forClass(HttpEntity.class);
        verify(http).postForEntity(anyString(), request.capture(), eq(Map.class));
        String body = request.getValue().getBody().toString();
        assertTrue(body.contains("client_credentials"));
        assertTrue(body.contains("client_secret"));
        assertFalse(body.contains("grant_type=password"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void createsKeycloakUserWithPasswordCredentialAndReturnsId() {
        URI uri = URI.create("http://localhost:8443/admin/realms/ecom-app/users/test-user-id");
        when(http.postForEntity(eq("http://localhost:8443/admin/realms/ecom-app/users"),
                any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.status(HttpStatus.CREATED).location(uri).body(""));

        UserRequest request = new UserRequest();
        request.setUserName("demo");
        request.setFirstName("Demo");
        request.setLastName("Customer");
        request.setEmail("demo@example.com");
        request.setPassword("safe-test-password");

        assertEquals("test-user-id", service.createUser("token", request));

        var captor = org.mockito.ArgumentCaptor.forClass(HttpEntity.class);
        verify(http).postForEntity(anyString(), captor.capture(), eq(String.class));
        Map<String, Object> payload = (Map<String, Object>) captor.getValue().getBody();
        assertEquals("demo", payload.get("username"));
        Map<String, Object> credential = (Map<String, Object>)
                ((java.util.List<?>) payload.get("credentials")).get(0);
        assertEquals("password", credential.get("type"));
        assertEquals("safe-test-password", credential.get("value"));
    }
}
