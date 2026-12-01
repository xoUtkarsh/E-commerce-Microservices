package com.ecommerce.order.dto;

import lombok.Data;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Data
public class CartItemRequest {
    @NotNull
    @Min(1)
    private Long productId;
    @NotNull
    @Min(1)
    private Integer quantity;
}
