
package com.hcl.securityjwt.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresIn
) {}
