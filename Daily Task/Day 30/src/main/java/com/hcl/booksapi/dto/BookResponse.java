package com.hcl.booksapi.dto;

public record BookResponse(
        Long id,
        String title,
        String author,
        String category,
        int totalCopies
) {
}