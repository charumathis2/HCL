
package com.hcl.booksapi.dto;

import com.hcl.booksapi.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Request details required to create or update a book")
public record BookRequest(

        @Schema(description = "Title of the book", example = "Java Programming")
        @NotBlank(message = "Book title is required")
        @Size(min = 2, max = 100, message = "Title must contain 2 to 100 characters")
        String title,

        @Schema(description = "Name of the book author", example = "James Gosling")
        @NotBlank(message = "Author name is required")
        @Size(min = 2, max = 100, message = "Author name must contain 2 to 100 characters")
        String author,

        @Schema(description = "Book category", example = "Programming")
        @NotBlank(message = "Category is required")
        @Size(max = 100, message = "Category must not exceed 100 characters")
        String category,

        @Schema(description = "Number of available copies", example = "5")
        @NotNull(message = "Total copies is required")
        @Positive(message = "Total copies must be greater than zero")
        Integer totalCopies,

        @Schema(description = "Valid 13-digit ISBN number", example = "9780134685991")
        @NotBlank(message = "ISBN is required")
        @ValidIsbn
        String isbn

) {
}
