package com.ecommerce.order.services;

import com.ecommerce.order.clients.ProductServiceClient;
import com.ecommerce.order.clients.UserServiceClient;
import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.ProductResponse;
import com.ecommerce.order.dto.UserResponse;
import com.ecommerce.order.models.CartItem;
import com.ecommerce.order.repository.CartItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CartServiceTest {
    private CartItemRepository repository;
    private ProductServiceClient products;
    private UserServiceClient users;
    private CartService service;

    @BeforeEach
    void setup() {
        repository = mock(CartItemRepository.class);
        products = mock(ProductServiceClient.class);
        users = mock(UserServiceClient.class);
        service = new CartService(repository, products, users);
    }

    private CartItemRequest request(int quantity) {
        CartItemRequest r = new CartItemRequest();
        r.setProductId(42L);
        r.setQuantity(quantity);
        return r;
    }

    private void availableProduct(int stock, String price) {
        ProductResponse product = new ProductResponse();
        product.setId(42L);
        product.setStockQuantity(stock);
        product.setPrice(new BigDecimal(price));
        product.setActive(true);
        when(products.getProductDetails("42")).thenReturn(product);
        when(users.getUserDetails("user-1")).thenReturn(new UserResponse());
    }

    @Test
    void usesRealUnitPriceWhenAddingNewItem() {
        availableProduct(10, "49.95");
        assertTrue(service.addToCart("user-1", request(2)));
        var captured = org.mockito.ArgumentCaptor.forClass(CartItem.class);
        verify(repository).save(captured.capture());
        assertEquals(new BigDecimal("49.95"), captured.getValue().getPrice());
        assertEquals(2, captured.getValue().getQuantity());
    }

    @Test
    void rejectsAddingBeyondCombinedStock() {
        availableProduct(5, "49.95");
        CartItem existing = new CartItem();
        existing.setQuantity(4);
        when(repository.findByUserIdAndProductId("user-1", 42L)).thenReturn(existing);
        assertFalse(service.addToCart("user-1", request(2)));
        verify(repository, never()).save(any(CartItem.class));
    }

    @Test
    void rejectsInvalidQuantityWithoutCallingDownstreamService() {
        assertFalse(service.addToCart("user-1", request(-1)));
        verifyNoInteractions(products, users, repository);
    }
}
