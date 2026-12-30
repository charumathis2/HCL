package com.hcl.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Details returned for a publisher")
public record PublisherResponse(

        @Schema(description = "Unique publisher ID", example = "1")
        Long id,

        @Schema(description = "Name of the publisher", example = "O'Reilly Media")
        String name,

        @Schema(description = "Unique contact email address", example = "contact@oreilly.com")
        String email,

        @Schema(description = "City where the publisher is located", example = "Sebastopol")
        String city
) {
}
