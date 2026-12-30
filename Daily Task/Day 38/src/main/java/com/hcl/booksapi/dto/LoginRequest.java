package com.hcl.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Login credentials for obtaining JWT access and refresh tokens")
public record LoginRequest(
        @Schema(description = "Username", example = "admin")
        @NotBlank(message = "Username is required")
        String username,

        @Schema(description = "Password", example = "your-password")
        @NotBlank(message = "Password is required")
        String password
) {
}
