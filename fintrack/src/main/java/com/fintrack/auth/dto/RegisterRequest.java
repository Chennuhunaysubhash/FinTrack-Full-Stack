package com.fintrack.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "User registration request")
public record RegisterRequest(
        @Schema(description = "User's full name", example = "John Doe")
        @NotBlank String name,

        @Schema(description = "User's email address", example = "john.doe@example.com")
        @Email @NotBlank String email,

        @Schema(description = "User's password (min 8 characters)", example = "SecurePass123")
        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters") String password
) {
}
