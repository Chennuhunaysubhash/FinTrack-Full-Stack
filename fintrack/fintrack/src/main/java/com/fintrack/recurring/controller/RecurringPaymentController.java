package com.fintrack.recurring.controller;

import com.fintrack.common.enums.Frequency;
import com.fintrack.recurring.dto.RecurringPaymentRequest;
import com.fintrack.recurring.dto.RecurringPaymentResponse;
import com.fintrack.recurring.dto.RecurringPaymentUpdateRequest;
import com.fintrack.recurring.service.RecurringPaymentService;
import com.fintrack.common.dto.ApiResponse;
import com.fintrack.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "Recurring Payments", description = "Recurring payment schedules with idempotent processing")
@RestController
@RequestMapping("/api/recurring-payments")
public class RecurringPaymentController {

    private final RecurringPaymentService recurringPaymentService;

    public RecurringPaymentController(RecurringPaymentService recurringPaymentService) {
        this.recurringPaymentService = recurringPaymentService;
    }

    @Operation(
            summary = "Create a recurring payment",
            description = "Creates a new recurring payment schedule",
            tags = {"Recurring Payments"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Recurring payment created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token")
    })
    @PostMapping
    public ResponseEntity<ApiResponse> createRecurringPayment(@AuthenticationPrincipal SecurityUser securityUser,
                                                               @Parameter(description = "Recurring payment details", required = true)
                                                               @Valid @RequestBody RecurringPaymentRequest request) {
        try {
            RecurringPaymentResponse response = recurringPaymentService.createRecurringPayment(request, securityUser.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Recurring payment created successfully", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @Operation(
            summary = "List recurring payments",
            description = "Retrieves a paginated list of the authenticated user's recurring payments",
            tags = {"Recurring Payments"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping
    public ResponseEntity<ApiResponse> getRecurringPayments(@AuthenticationPrincipal SecurityUser securityUser,
                                                             @PageableDefault(size = 20) Pageable pageable) {
        Page<RecurringPaymentResponse> payments = recurringPaymentService.getRecurringPayments(securityUser.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success("Recurring payments retrieved", payments));
    }

    @Operation(
            summary = "Get a recurring payment by ID",
            description = "Retrieves a specific recurring payment by its ID",
            tags = {"Recurring Payments"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Recurring payment retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurring payment not found or access denied")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getRecurringPayment(@AuthenticationPrincipal SecurityUser securityUser,
                                                            @Parameter(description = "Recurring payment ID", example = "507f1f77bcf86cd799439015")
                                                             @PathVariable String id) {
        return recurringPaymentService.getRecurringPayment(id, securityUser.getId())
                .map(payment -> ResponseEntity.ok(ApiResponse.success("Recurring payment retrieved", payment)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Recurring payment not found or access denied")));
    }

    @Operation(
            summary = "Update a recurring payment",
            description = "Updates an existing recurring payment schedule",
            tags = {"Recurring Payments"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Recurring payment updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurring payment not found or access denied")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateRecurringPayment(@AuthenticationPrincipal SecurityUser securityUser,
                                                               @Parameter(description = "Recurring payment ID", example = "507f1f77bcf86cd799439015")
                                                                @PathVariable String id,
                                                               @Parameter(description = "Updated recurring payment details", required = true)
                                                                @Valid @RequestBody RecurringPaymentUpdateRequest request) {
        try {
            return recurringPaymentService.updateRecurringPayment(id, securityUser.getId(), request)
                    .map(payment -> ResponseEntity.ok(ApiResponse.success("Recurring payment updated", payment)))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(ApiResponse.error("Recurring payment not found or access denied")));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @Operation(
            summary = "Delete a recurring payment",
            description = "Deletes a recurring payment schedule",
            tags = {"Recurring Payments"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Recurring payment deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurring payment not found or access denied")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteRecurringPayment(@AuthenticationPrincipal SecurityUser securityUser,
                                                               @Parameter(description = "Recurring payment ID", example = "507f1f77bcf86cd799439015")
                                                                @PathVariable String id) {
        try {
            boolean deleted = recurringPaymentService.deleteRecurringPayment(id, securityUser.getId());
            if (deleted) {
                return ResponseEntity.ok(ApiResponse.success("Recurring payment deleted successfully"));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Recurring payment not found or access denied"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @Operation(
            summary = "Pause a recurring payment",
            description = "Pauses a recurring payment schedule",
            tags = {"Recurring Payments"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Recurring payment paused successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurring payment not found or access denied")
    })
    @PostMapping("/{id}/pause")
    public ResponseEntity<ApiResponse> pauseRecurringPayment(@AuthenticationPrincipal SecurityUser securityUser,
                                                              @Parameter(description = "Recurring payment ID", example = "507f1f77bcf86cd799439015")
                                                               @PathVariable String id) {
        try {
            recurringPaymentService.pauseRecurringPayment(id, securityUser.getId());
            return ResponseEntity.ok(ApiResponse.success("Recurring payment paused successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @Operation(
            summary = "Resume a recurring payment",
            description = "Resumes a paused recurring payment schedule",
            tags = {"Recurring Payments"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Recurring payment resumed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Recurring payment not found or access denied")
    })
    @PostMapping("/{id}/resume")
    public ResponseEntity<ApiResponse> resumeRecurringPayment(@AuthenticationPrincipal SecurityUser securityUser,
                                                               @Parameter(description = "Recurring payment ID", example = "507f1f77bcf86cd799439015")
                                                                @PathVariable String id) {
        try {
            recurringPaymentService.resumeRecurringPayment(id, securityUser.getId());
            return ResponseEntity.ok(ApiResponse.success("Recurring payment resumed successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @Operation(
            summary = "Get recurring payments by status",
            description = "Retrieves recurring payments filtered by status (ACTIVE or PAUSED)",
            tags = {"Recurring Payments"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse> getByStatus(@AuthenticationPrincipal SecurityUser securityUser,
                                                    @Parameter(description = "Status (ACTIVE or PAUSED)", example = "ACTIVE")
                                                     @PathVariable String status,
                                                    @PageableDefault(size = 20) Pageable pageable) {
        Page<RecurringPaymentResponse> payments = recurringPaymentService.getRecurringPaymentsByStatus(
                securityUser.getId(), status, pageable);
        return ResponseEntity.ok(ApiResponse.success("Recurring payments retrieved", payments));
    }

    @Operation(
            summary = "Get recurring payments by frequency",
            description = "Retrieves recurring payments filtered by frequency",
            tags = {"Recurring Payments"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/frequency/{frequency}")
    public ResponseEntity<ApiResponse> getByFrequency(@AuthenticationPrincipal SecurityUser securityUser,
                                                       @Parameter(description = "Frequency (DAILY, WEEKLY, MONTHLY, QUARTERLY, YEARLY)", example = "MONTHLY")
                                                        @PathVariable Frequency frequency,
                                                       @PageableDefault(size = 20) Pageable pageable) {
        Page<RecurringPaymentResponse> payments = recurringPaymentService.getRecurringPaymentsByFrequency(
                securityUser.getId(), frequency, pageable);
        return ResponseEntity.ok(ApiResponse.success("Recurring payments retrieved", payments));
    }
}
