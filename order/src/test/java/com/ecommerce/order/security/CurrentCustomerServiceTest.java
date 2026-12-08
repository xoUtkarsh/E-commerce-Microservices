package com.ecommerce.order.security;

import com.ecommerce.order.clients.UserServiceClient;
import com.ecommerce.order.dto.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CurrentCustomerServiceTest {
    private UserServiceClient client;
    private CurrentCustomerService resolver;

    @BeforeEach
    void setUp() {
        client = mock(UserServiceClient.class);
        resolver = new CurrentCustomerService(client);
    }

    private Jwt token(String subject) {
        return new Jwt("signed-access-token", Instant.now(),
                Instant.now().plusSeconds(300),
                Map.of("alg", "RS256"), Map.of("sub", subject));
    }

    @Test
    void usesLinkedProfileIdRatherThanJwtSubject() {
        UserResponse profile = new UserResponse();
        profile.setId("mongo-user-123");
        when(client.getCurrentUser("Bearer signed-access-token")).thenReturn(profile);

        assertEquals("mongo-user-123", resolver.resolveUserId(token("jwt-subject-456")));
        verify(client).getCurrentUser("Bearer signed-access-token");
    }

    @Test
    void rejectsMissingJwt() {
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class, () -> resolver.resolveUserId(null));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
        verifyNoInteractions(client);
    }

    @Test
    void rejectsUnlinkedProfile() {
        when(client.getCurrentUser("Bearer signed-access-token")).thenReturn(null);
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class, () -> resolver.resolveUserId(token("unlinked")));
        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
    }
}
