package com.fintrack.category.dto;

import com.fintrack.common.enums.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Category response")
public record CategoryResponse(
        @Schema(description = "Category ID", example = "507f1f77bcf86cd799439012")
        String id,

        @Schema(description = "User ID", example = "507f1f77bcf86cd799439011")
        String userId,

        @Schema(description = "Category type", example = "EXPENSE")
        TransactionType type,

        @Schema(description = "Category name", example = "Food")
        String name,

        @Schema(description = "Category description", example = "Food and dining expenses")
        String description,

        @Schema(description = "Is system category", example = "false")
        boolean isSystem,

        @Schema(description = "Is category active", example = "true")
        boolean isActive,

        @Schema(description = "Creation timestamp", example = "2026-12-10T10:00:00Z")
        Instant createdAt,

        @Schema(description = "Last update timestamp", example = "2026-12-10T10:00:00Z")
        Instant updatedAt
) {
}
