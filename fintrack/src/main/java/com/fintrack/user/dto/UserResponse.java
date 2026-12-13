package com.fintrack.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "User profile response")
public record UserResponse(
        @Schema(description = "User ID", example = "507f1f77bcf86cd799439011")
        String id,

        @Schema(description = "User's full name", example = "John Doe")
        String name,

        @Schema(description = "User's email address", example = "john.doe@example.com")
        String email,

        @Schema(description = "Account status", example = "ACTIVE")
        String status,

        @Schema(description = "Preferred currency code", example = "INR")
        String preferredCurrency,

        @Schema(description = "User's timezone", example = "Asia/Kolkata")
        String timezone,

        @Schema(description = "Two-factor authentication enabled", example = "false")
        Boolean twoFactorEnabled,

        @Schema(description = "Account creation timestamp", example = "2026-12-10T10:00:00Z")
        Instant createdAt
) {
}
