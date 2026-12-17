
package com.farmersmarket.authservice.dto;

public record UserListResponse(
        Long id,
        String fullName,
        String email,
        String role,
        String phone
) {}
