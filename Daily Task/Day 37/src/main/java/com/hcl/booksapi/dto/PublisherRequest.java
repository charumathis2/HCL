package com.hcl.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request details required to create or update a publisher")
public record PublisherRequest(

        @Schema(description = "Name of the publisher", example = "O'Reilly Media")
        @NotBlank(message = "Publisher name is required")
        @Size(max = 100, message = "Publisher name must not exceed 100 characters")
        String name,

        @Schema(description = "Unique contact email address", example = "contact@oreilly.com")
        @NotBlank(message = "Publisher email is required")
        @Email(message = "Publisher email must be a valid email address")
        @Size(max = 150, message = "Publisher email must not exceed 150 characters")
        String email,

        @Schema(description = "City where the publisher is located", example = "Sebastopol")
        @NotBlank(message = "Publisher city is required")
        @Size(max = 100, message = "Publisher city must not exceed 100 characters")
        String city
) {
}
