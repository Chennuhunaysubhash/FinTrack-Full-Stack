package com.fintrack.category.dto;

import com.fintrack.common.enums.TransactionType;
import com.fintrack.validation.annotation.ValidTransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Category update request")
public record CategoryUpdateRequest(
        @Schema(description = "Category type (INCOME or EXPENSE)", example = "INCOME")
        @ValidTransactionType String type,

        @Schema(description = "Category name (1-50 characters)", example = "Groceries")
        @NotBlank(message = "Category name is required")
        @Size(min = 1, max = 50, message = "Category name must be between 1 and 50 characters") String name,

        @Schema(description = "Category description (max 200 characters)", example = "Grocery and supermarket expenses")
        @Size(max = 200, message = "Description must not exceed 200 characters") String description
) {
}
