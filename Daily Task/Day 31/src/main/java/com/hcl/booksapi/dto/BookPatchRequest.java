package com.hcl.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Fields that can be updated partially")
public record BookPatchRequest(

        @Schema(description = "Updated book title", example = "Java Programming Updated")
        @Size(min = 2, max = 100, message = "Title must contain 2 to 100 characters")
        String title,

        @Schema(description = "Updated author name", example = "James Gosling")
        @Size(min = 2, max = 100, message = "Author name must contain 2 to 100 characters")
        String author,

        @Schema(description = "Updated book category", example = "Programming")
        @Size(min = 2, max = 100, message = "Category must contain 2 to 100 characters")
        String category,

        @Schema(description = "Updated number of copies", example = "10")
        @Positive(message = "Total copies must be greater than zero")
        Integer totalCopies

) {
}