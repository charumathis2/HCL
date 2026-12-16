package com.hcl.booksapi.dto;

public record BookRequest(
        String title,
        String author,
        String category,
        int totalCopies
) {
}