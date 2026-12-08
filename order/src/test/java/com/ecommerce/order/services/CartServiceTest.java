package com.ecommerce.order.services;

import com.ecommerce.order.clients.ProductServiceClient;
import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.ProductResponse;
import com.ecommerce.order.models.CartItem;
import com.ecommerce.order.repository.CartItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CartServiceTest {
    private CartItemRepository cartRepository;
    private ProductServiceClient productClient;
    private CartService service;

    @BeforeEach void setup() {
        cartRepository = mock(CartItemRepository.class);
        productClient = mock(ProductServiceClient.class);
        service = new CartService(cartRepository, productClient);
    }
    private CartItemRequest request(int quantity) {
        CartItemRequest dto = new CartItemRequest();
        dto.setProductId(42L);
        dto.setQuantity(quantity);
        return dto;
    }
    private void product(int available, String price) {
        ProductResponse p = new ProductResponse();
        p.setActive(true);
        p.setStockQuantity(available);
        p.setPrice(new BigDecimal(price));
        when(productClient.getProductDetails("42")).thenReturn(p);
    }
    @Test void storesActualPrice() {
        product(20, "49.95");
        assertTrue(service.addToCart("mongo-user", request(2)));
        var captor = org.mockito.ArgumentCaptor.forClass(CartItem.class);
        verify(cartRepository).save(captor.capture());
        assertEquals(new BigDecimal("49.95"), captor.getValue().getPrice());
        assertEquals(2, captor.getValue().getQuantity());
    }
    @Test void checksCombinedQuantityAgainstStock() {
        product(5, "49.95");
        CartItem current = new CartItem();
        current.setQuantity(4);
        when(cartRepository.findByUserIdAndProductId("mongo-user", 42L)).thenReturn(current);
        assertFalse(service.addToCart("mongo-user", request(3)));
        verify(cartRepository, never()).save(any(CartItem.class));
    }
    @Test void refusesInvalidQuantityWithoutDownstreamRequest() {
        assertFalse(service.addToCart("mongo-user", request(-2)));
        verifyNoInteractions(productClient);
    }
}
