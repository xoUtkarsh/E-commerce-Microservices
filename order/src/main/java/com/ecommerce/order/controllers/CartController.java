package com.ecommerce.order.controllers;

import com.ecommerce.order.dto.CartItemRequest;
import jakarta.validation.Valid;
import com.ecommerce.order.models.CartItem;
import com.ecommerce.order.security.CurrentCustomerService;
import com.ecommerce.order.services.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final CurrentCustomerService currentCustomerService;

    @PostMapping
    public ResponseEntity<String> addToCart(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CartItemRequest request) {
        String userId = currentCustomerService.resolveUserId(jwt);
        if (!cartService.addToCart(userId, request)) {
            return ResponseEntity.badRequest().body("Not able to complete the request");
        }
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Void> removeFromCart(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long productId) {
        String userId = currentCustomerService.resolveUserId(jwt);
        boolean deleted = cartService.deleteItemFromCart(userId, productId);
        return deleted ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<List<CartItem>> getCart(@AuthenticationPrincipal Jwt jwt) {
        String userId = currentCustomerService.resolveUserId(jwt);
        return ResponseEntity.ok(cartService.getCart(userId));
    }
}
