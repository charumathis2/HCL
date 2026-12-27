package com.hcl.booksapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PublisherRequest(

        @NotBlank(message = "Publisher name is required")
        String name,

        @NotBlank(message = "Publisher email is required")
        @Email(message = "Publisher email must be a valid email address")
        String email,

        @NotBlank(message = "Publisher city is required")
        String city
) {
}
