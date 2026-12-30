package com.hcl.day39.model;

import java.time.Instant;

public record Order(
        Long id,
        String owner,
        String itemName,
        int quantity,
        String status,
        Instant createdAt
) {
}
