
package com.hcl.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Details returned for a book")
public record BookResponse(

        @Schema(description = "Unique book ID", example = "1")
        Long id,

        @Schema(description = "Title of the book", example = "Java Programming")
        String title,

        @Schema(description = "Author of the book", example = "James Gosling")
        String author,

        @Schema(description = "Book category", example = "Programming")
        String category,

        @Schema(description = "Number of available copies", example = "5")
        Integer totalCopies

) {
}
