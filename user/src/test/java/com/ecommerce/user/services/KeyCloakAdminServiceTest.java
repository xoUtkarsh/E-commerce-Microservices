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
    private final RestTemplate restTemplate = mock(RestTemplate.class);
    private final KeyCloakAdminService service = new KeyCloakAdminService(
            restTemplate, "http://localhost:8443/", "ecom-app", "service-admin", "test-secret");

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void requestsServiceAccountTokenAtCorrectUrl() {
        when(restTemplate.postForEntity(
                eq("http://localhost:8443/realms/ecom-app/protocol/openid-connect/token"),
                any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.ok((Map) Map.of("access_token", "sample")));
        assertEquals("sample", service.getAdminAccessToken());
        var captor = org.mockito.ArgumentCaptor.forClass(HttpEntity.class);
        verify(restTemplate).postForEntity(anyString(), captor.capture(), eq(Map.class));
        assertTrue(captor.getValue().getBody().toString().contains("client_credentials"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void createsValidUserAndReturnsIdentityId() {
        when(restTemplate.postForEntity(
                eq("http://localhost:8443/admin/realms/ecom-app/users"),
                any(HttpEntity.class), eq(String.class)))
                .thenReturn(ResponseEntity.status(HttpStatus.CREATED)
                        .location(URI.create("http://localhost:8443/admin/realms/ecom-app/users/abc-123"))
                        .body(""));
        UserRequest request = new UserRequest();
        request.setUserName("example");
        request.setFirstName("A");
        request.setLastName("B");
        request.setEmail("a@example.com");
        request.setPassword("test-password-123");
        assertEquals("abc-123", service.createUser("token", request));
        var captor = org.mockito.ArgumentCaptor.forClass(HttpEntity.class);
        verify(restTemplate).postForEntity(anyString(), captor.capture(), eq(String.class));
        Map<String,Object> payload = (Map<String,Object>) captor.getValue().getBody();
        assertEquals("example", payload.get("username"));
        Map<String,Object> credential =
                (Map<String,Object>) ((java.util.List<?>) payload.get("credentials")).get(0);
        assertEquals("password", credential.get("type"));
        assertEquals("test-password-123", credential.get("value"));
    }
}
