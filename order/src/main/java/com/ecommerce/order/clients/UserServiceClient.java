package com.ecommerce.order.clients;

import com.ecommerce.order.dto.UserResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface UserServiceClient {

    // User Service validates this bearer token independently before returning the profile.
    @GetExchange("/api/users/me")
    UserResponse getCurrentUser(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization);
}
