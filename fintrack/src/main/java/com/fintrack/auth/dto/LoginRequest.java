package com.fintrack.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "User login request")
public record LoginRequest(
        @Schema(description = "User's email address", example = "john.doe@example.com")
        @Email @NotBlank String email,

        @Schema(description = "User's password", example = "SecurePass123")
        @NotBlank String password
) {
}
