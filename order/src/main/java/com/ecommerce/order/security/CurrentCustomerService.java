package com.ecommerce.order.security;

import com.ecommerce.order.clients.UserServiceClient;
import com.ecommerce.order.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CurrentCustomerService {

    private final UserServiceClient userServiceClient;

    public String resolveUserId(Jwt verifiedJwt) {
        if (verifiedJwt == null || verifiedJwt.getSubject() == null
                || verifiedJwt.getSubject().isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        // The MongoDB user ID is distinct from the identity provider's JWT subject.
        // Never accept this value from an X-User-ID header supplied by a client.
        UserResponse profile = userServiceClient.getCurrentUser(
                "Bearer " + verifiedJwt.getTokenValue());

        if (profile == null || profile.getId() == null || profile.getId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No linked customer profile");
        }
        return profile.getId();
    }
}
