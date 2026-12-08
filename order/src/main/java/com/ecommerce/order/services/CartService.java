package com.ecommerce.order.services;

import com.ecommerce.order.clients.ProductServiceClient;
import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.ProductResponse;
import com.ecommerce.order.models.CartItem;
import com.ecommerce.order.repository.CartItemRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductServiceClient productServiceClient;

    public boolean addToCart(String userId, CartItemRequest request) {
        // Look for product
        if (userId == null || userId.isBlank() || request == null
                || request.getProductId() == null || request.getProductId() <= 0
                || request.getQuantity() == null || request.getQuantity() <= 0) {
            return false;
        }
        ProductResponse productResponse = productServiceClient.getProductDetails(String.valueOf(request.getProductId()));
        if (productResponse == null || !Boolean.TRUE.equals(productResponse.getActive())
                || productResponse.getPrice() == null || productResponse.getPrice().signum() < 0
                || productResponse.getStockQuantity() == null) {
            return false;
        }

        // User identity has already been verified and resolved by the controller.
//
//        Optional<User> userOpt = userRepository.findById(Long.valueOf(userId));
//        if (userOpt.isEmpty())
//            return false;

//        User user = userOpt.get();

        CartItem existingCartItem = cartItemRepository.findByUserIdAndProductId(userId, request.getProductId());
        long combined = (long) request.getQuantity()
                + (existingCartItem == null ? 0L : existingCartItem.getQuantity());
        if (combined > productResponse.getStockQuantity() || combined > Integer.MAX_VALUE) {
            return false;
        }

        if (existingCartItem != null) {
            // Update the quantity
            existingCartItem.setQuantity((int) combined);
            existingCartItem.setPrice(productResponse.getPrice());
            cartItemRepository.save(existingCartItem);
        } else {
            // Create new cart item
            CartItem cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity());
            cartItem.setPrice(productResponse.getPrice());
            cartItemRepository.save(cartItem);
        }
        return true;
    }

    public boolean deleteItemFromCart(String userId, Long productId) {
        CartItem cartItem= cartItemRepository.findByUserIdAndProductId(userId, productId);

        if (cartItem!=null){
            cartItemRepository.delete(cartItem);
            return true;
        }
        return false;
    }

    public List<CartItem> getCart(String userId) {
        return cartItemRepository.findByUserId(userId);
    }

    public void clearCart(String userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}
