package com.hcl.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Result returned after borrowing a book copy")
public record BorrowBookResponse(

        @Schema(description = "Book ID", example = "1")
        Long bookId,

        @Schema(description = "Updated number of borrowed copies", example = "1")
        int borrowedCopies,

        @Schema(description = "Total number of copies", example = "5")
        int totalCopies,

        @Schema(description = "Status message", example = "Book borrowed successfully")
        String message
) {
}
