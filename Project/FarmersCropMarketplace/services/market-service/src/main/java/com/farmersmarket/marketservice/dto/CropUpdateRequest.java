package com.farmersmarket.marketservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CropUpdateRequest(

        @NotBlank
        @Size(max = 100)
        String cropName,

        @NotNull
        @Positive
        Long categoryId,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal pricePerKg,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal quantityKg,

        @Size(max = 500)
        String description

) {}