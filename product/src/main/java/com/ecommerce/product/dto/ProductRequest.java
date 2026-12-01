package com.ecommerce.product.dto;

import lombok.Data;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Data
public class ProductRequest {
    @NotBlank
    private String name;
    private String description;
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal price;
    @NotNull
    @Min(0)
    private Integer stockQuantity;
    @NotBlank
    private String category;
    private String imageUrl;
}
