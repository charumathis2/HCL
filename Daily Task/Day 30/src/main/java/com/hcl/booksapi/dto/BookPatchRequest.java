
package com.hcl.booksapi.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BookPatchRequest(

        @Size(min = 2, max = 100, message = "Title must contain 2 to 100 characters")
        String title,

        @Size(min = 2, max = 100, message = "Author name must contain 2 to 100 characters")
        String author,

        @Size(min = 2, max = 100, message = "Category must contain 2 to 100 characters")
        String category,

        @Positive(message = "Total copies must be greater than zero")
        Integer totalCopies

) {
}
