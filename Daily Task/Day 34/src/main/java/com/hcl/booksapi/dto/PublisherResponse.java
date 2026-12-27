package com.hcl.booksapi.dto;

public record PublisherResponse(
        Long id,
        String name,
        String email,
        String city
) {
}
