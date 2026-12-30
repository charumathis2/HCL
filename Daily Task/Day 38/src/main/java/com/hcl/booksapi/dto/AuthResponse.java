package com.hcl.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "JWT access and refresh token response")
public record AuthResponse(
        @Schema(description = "Short-lived JWT access token (5 minutes)")
        String accessToken,

        @Schema(description = "Long-lived JWT refresh token")
        String refreshToken,

        @Schema(description = "Token type", example = "Bearer")
        String tokenType,

        @Schema(description = "Access token lifetime in seconds", example = "300")
        long expiresInSeconds
) {
}
