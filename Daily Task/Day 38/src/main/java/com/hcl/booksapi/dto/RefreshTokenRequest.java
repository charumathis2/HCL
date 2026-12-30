package com.hcl.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request containing the refresh token to rotate")
public record RefreshTokenRequest(
        @Schema(description = "Valid non-revoked JWT refresh token")
        @NotBlank(message = "Refresh token is required")
        String refreshToken
) {
}
