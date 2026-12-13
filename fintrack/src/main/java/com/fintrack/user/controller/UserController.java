package com.fintrack.user.controller;

import com.fintrack.auth.dto.ChangePasswordRequest;
import com.fintrack.common.dto.ApiResponse;
import com.fintrack.common.enums.Currency;
import com.fintrack.user.dto.UserResponse;
import com.fintrack.user.repository.UserRepository;
import com.fintrack.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@Tag(name = "Users", description = "Current user profile management")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Operation(
            summary = "Get current user profile",
            description = "Retrieves the authenticated user's profile information",
            tags = {"Users"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getProfile(@AuthenticationPrincipal SecurityUser securityUser) {
        com.fintrack.user.document.User user = userRepository.findById(securityUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        UserResponse response = new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getStatus(),
                user.getPreferredCurrency
                        () != null ? user.getPreferredCurrency().name() : null,
                user.getTimezone(),
                user.getTwoFactorEnabled(),
                user.getCreatedAt()
        );
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", response));
    }

    @Operation(
            summary = "Update current user profile",
            description = "Updates the authenticated user's profile name, preferred currency, and timezone",
            tags = {"Users"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/me")
    public ResponseEntity<ApiResponse> updateProfile(@AuthenticationPrincipal SecurityUser securityUser,
                                                      @Valid @RequestBody UpdateProfileRequest request) {
        com.fintrack.user.document.User user = userRepository.findById(securityUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setName(request.name());
        if (request.preferredCurrency() != null) {
            user.setPreferredCurrency(Currency.valueOf(request.preferredCurrency()));
        }
        if (request.timezone() != null) {
            user.setTimezone(request.timezone());
        }
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);

        UserResponse response = new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getStatus(),
                user.getPreferredCurrency() != null ? user.getPreferredCurrency().name() : null,
                user.getTimezone(),
                user.getTwoFactorEnabled(),
                user.getCreatedAt()
        );
        return ResponseEntity.ok(ApiResponse.success("Profile updated", response));
    }

    @Operation(
            summary = "Change password",
            description = "Changes the authenticated user's password after verifying current password",
            tags = {"Users"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password changed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid current password or validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse> changePassword(@AuthenticationPrincipal SecurityUser securityUser,
                                                       @Valid @RequestBody ChangePasswordRequest request) {
        com.fintrack.user.document.User user = userRepository.findById(securityUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Current password is incorrect"));
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);

        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
    }

    @Operation(
            summary = "Toggle two-factor authentication",
            description = "Enables or disables two-factor authentication for the authenticated user",
            tags = {"Users"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Two-factor authentication updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/me/two-factor")
    public ResponseEntity<ApiResponse> toggleTwoFactor(@AuthenticationPrincipal SecurityUser securityUser,
                                                        @RequestParam boolean enabled) {
        com.fintrack.user.document.User user = userRepository.findById(securityUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setTwoFactorEnabled(enabled);
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);

        return ResponseEntity.ok(ApiResponse.success(
                "Two-factor authentication " + (enabled ? "enabled" : "disabled"),
                user.getTwoFactorEnabled()
        ));
    }

    @Operation(
            summary = "Delete account",
            description = "Permanently deletes the authenticated user's account and all associated data",
            tags = {"Users"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid password"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse> deleteAccount(@AuthenticationPrincipal SecurityUser securityUser,
                                                      @Valid @RequestBody DeleteAccountRequest request) {
        com.fintrack.user.document.User user = userRepository.findById(securityUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Password is incorrect"));
        }

        userRepository.delete(user);

        return ResponseEntity.ok(ApiResponse.success("Account deleted successfully", null));
    }

    public record UpdateProfileRequest(
            @Schema(description = "User's name", example = "John Doe")
            @NotBlank(message = "Name is required") String name,

            @Schema(description = "Preferred currency code", example = "INR")
            String preferredCurrency,

            @Schema(description = "User's timezone", example = "Asia/Kolkata")
            String timezone
    ) {
    }

    public record DeleteAccountRequest(
            @Schema(description = "User's current password for confirmation", example = "SecurePass123")
            @NotBlank(message = "Password is required") String password
    ) {
    }
}
