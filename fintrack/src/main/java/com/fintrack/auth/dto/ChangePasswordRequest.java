package com.fintrack.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Password change request")
public record ChangePasswordRequest(
        @Schema(description = "User's current password", example = "OldPass123")
        @NotBlank String currentPassword,

        @Schema(description = "User's new password (min 8 characters)", example = "NewPass456")
        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters") String newPassword
) {
}
