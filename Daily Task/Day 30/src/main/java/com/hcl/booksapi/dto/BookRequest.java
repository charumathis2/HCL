
package com.hcl.booksapi.dto;

import com.hcl.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BookRequest(

        @NotBlank(message = "Book title is required")
        @Size(min = 2, max = 100, message = "Title must contain 2 to 100 characters")
        String title,

        @NotBlank(message = "Author name is required")
        @Size(min = 2, max = 100, message = "Author name must contain 2 to 100 characters")
        String author,

        @NotBlank(message = "Category is required")
        String category,

        @Positive(message = "Total copies must be greater than zero")
        Integer totalCopies,

        @NotBlank(message = "ISBN is required")
        @ValidIsbn
        String isbn
) {
}
