package com.hcl.day39.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Strict allowlisted input DTO — caller CANNOT supply owner, id, or status (prevents mass assignment).
 */
public record CreateOrderRequest(
        @NotBlank(message = "itemName is required")
        @Size(max = 120, message = "itemName must be <= 120 characters")
        String itemName,

        @Min(value = 1, message = "quantity must be at least 1")
        int quantity
) {
}
