package com.farmersmarket.marketservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CropCreateRequest(

        @NotBlank(message = "Crop name is required")
        @Size(max = 100)
        String cropName,

        @NotNull(message = "Category ID is required")
        @Positive
        Long categoryId,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01")
        BigDecimal pricePerKg,

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.01")
        BigDecimal quantityKg,

        @Size(max = 500)
        String description

) {}