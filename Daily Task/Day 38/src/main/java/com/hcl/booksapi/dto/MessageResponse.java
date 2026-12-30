package com.hcl.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Simple status message response")
public record MessageResponse(
        @Schema(description = "Outcome message", example = "Logged out successfully")
        String message
) {
}
