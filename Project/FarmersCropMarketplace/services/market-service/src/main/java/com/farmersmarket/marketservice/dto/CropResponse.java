package com.farmersmarket.marketservice.dto;

import com.farmersmarket.marketservice.entity.CropStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CropResponse(
        Long id,
        Long farmerId,
        String cropName,
        String categoryName,
        BigDecimal pricePerKg,
        BigDecimal quantityKg,
        String description,
        CropStatus status,
        List<String> imageUrls,
        LocalDateTime createdAt
) {}