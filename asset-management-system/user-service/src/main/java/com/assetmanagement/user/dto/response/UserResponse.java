package com.assetmanagement.user.dto.response;

import com.assetmanagement.user.Enums.Role;

import java.time.Instant;

public record UserResponse(
        Long id,
        String employeeCode,
        String firstName,
        String lastName,
        String email,
        Role role,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}