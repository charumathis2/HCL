package com.hcl.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Optional logout request body supplying the refresh token to revoke")
public record LogoutRequest(
        @Schema(description = "Refresh token to revoke alongside the current access token")
        String refreshToken
) {
}
