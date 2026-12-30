package com.hcl.day39.dto;

import java.time.Instant;

public record OrderResponse(
        Long id,
        String owner,
        String itemName,
        int quantity,
        String status,
        Instant createdAt
) {
}
