package com.fintrack.transaction.controller;

import com.fintrack.common.dto.ApiResponse;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.transaction.dto.TransactionRequest;
import com.fintrack.transaction.dto.TransactionResponse;
import com.fintrack.transaction.dto.TransactionUpdateRequest;
import com.fintrack.transaction.service.TransactionService;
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

@Tag(name = "Transactions", description = "Income and expense transaction CRUD, filter, and search")
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Operation(
            summary = "Create a transaction",
            description = "Creates a new income or expense transaction for the authenticated user",
            tags = {"Transactions"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Transaction created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token")
    })
    @PostMapping
    public ResponseEntity<ApiResponse> createTransaction(@AuthenticationPrincipal SecurityUser securityUser,
                                                          @Parameter(description = "Transaction details", required = true)
                                                          @Valid @RequestBody TransactionRequest request) {
        TransactionResponse response = transactionService.createTransaction(request, securityUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Transaction created successfully", response));
    }

    @Operation(
            summary = "List transactions",
            description = "Retrieves a paginated list of the authenticated user's transactions",
            tags = {"Transactions"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping
    public ResponseEntity<ApiResponse> getTransactions(@AuthenticationPrincipal SecurityUser securityUser,
                                                        @PageableDefault(size = 20) Pageable pageable) {
        Page<TransactionResponse> transactions = transactionService.getTransactions(securityUser.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved", transactions));
    }

    @Operation(
            summary = "Get a transaction by ID",
            description = "Retrieves a specific transaction by its ID (must belong to authenticated user)",
            tags = {"Transactions"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Transaction retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Transaction not found or access denied")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getTransaction(@AuthenticationPrincipal SecurityUser securityUser,
                                                       @Parameter(description = "Transaction ID", example = "507f1f77bcf86cd799439013")
                                                        @PathVariable String id) {
        return transactionService.getTransaction(id, securityUser.getId())
                .map(transaction -> ResponseEntity.ok(ApiResponse.success("Transaction retrieved", transaction)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Transaction not found or access denied")));
    }

    @Operation(
            summary = "Update a transaction",
            description = "Updates an existing transaction (must belong to authenticated user)",
            tags = {"Transactions"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Transaction updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Transaction not found or access denied")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateTransaction(@AuthenticationPrincipal SecurityUser securityUser,
                                                          @Parameter(description = "Transaction ID", example = "507f1f77bcf86cd799439013")
                                                           @PathVariable String id,
                                                          @Parameter(description = "Updated transaction details", required = true)
                                                          @Valid @RequestBody TransactionUpdateRequest request) {
        return transactionService.updateTransaction(id, securityUser.getId(), request)
                .map(transaction -> ResponseEntity.ok(ApiResponse.success("Transaction updated", transaction)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Transaction not found or access denied")));
    }

    @Operation(
            summary = "Delete a transaction",
            description = "Deletes a transaction (must belong to authenticated user)",
            tags = {"Transactions"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Transaction deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Transaction not found or access denied")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteTransaction(@AuthenticationPrincipal SecurityUser securityUser,
                                                          @Parameter(description = "Transaction ID", example = "507f1f77bcf86cd799439013")
                                                           @PathVariable String id) {
        boolean deleted = transactionService.deleteTransaction(id, securityUser.getId());
        if (deleted) {
            return ResponseEntity.ok(ApiResponse.success("Transaction deleted successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Transaction not found or access denied"));
    }

    @Operation(
            summary = "Search transactions",
            description = "Searches transactions by description keyword",
            tags = {"Transactions"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/search")
    public ResponseEntity<ApiResponse> searchTransactions(@AuthenticationPrincipal SecurityUser securityUser,
                                                           @Parameter(description = "Search keyword", example = "grocery")
                                                            @RequestParam String q,
                                                           @PageableDefault(size = 20) Pageable pageable) {
        Page<TransactionResponse> results = transactionService.searchTransactions(securityUser.getId(), q, pageable);
        return ResponseEntity.ok(ApiResponse.success("Search results", results));
    }

    @Operation(
            summary = "Filter transactions",
            description = "Filters transactions by type, category, and/or date range",
            tags = {"Transactions"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/filter")
    public ResponseEntity<ApiResponse> filterTransactions(@AuthenticationPrincipal SecurityUser securityUser,
                                                           @Parameter(description = "Transaction type (INCOME or EXPENSE)")
                                                               @RequestParam(required = false) String type,
                                                           @Parameter(description = "Category ID")
                                                               @RequestParam(required = false) String categoryId,
                                                           @Parameter(description = "Start date (YYYY-MM-DD)", example = "2026-12-01")
                                                               @RequestParam(required = false) String startDate,
                                                           @Parameter(description = "End date (YYYY-MM-DD)", example = "2026-12-31")
                                                               @RequestParam(required = false) String endDate,
                                                           @PageableDefault(size = 20) Pageable pageable) {
        Page<TransactionResponse> results;

        try {
            if (type != null && categoryId != null && startDate != null && endDate != null) {
                results = transactionService.getTransactionsByTypeAndDateRange(
                        securityUser.getId(),
                        TransactionType.valueOf(type.toUpperCase()),
                        LocalDate.parse(startDate),
                        LocalDate.parse(endDate),
                        pageable
                );
            } else if (type != null && categoryId != null) {
                results = transactionService.getTransactionsByTypeAndCategory(
                        securityUser.getId(),
                        TransactionType.valueOf(type.toUpperCase()),
                        categoryId,
                        pageable
                );
            } else if (type != null) {
                results = transactionService.getTransactionsByType(securityUser.getId(),
                        TransactionType.valueOf(type.toUpperCase()), pageable);
            } else if (categoryId != null) {
                results = transactionService.getTransactionsByCategory(securityUser.getId(), categoryId, pageable);
            } else if (startDate != null && endDate != null) {
                results = transactionService.getTransactionsByDateRange(
                        securityUser.getId(),
                        LocalDate.parse(startDate),
                        LocalDate.parse(endDate).plusDays(1),
                        pageable
                );
            } else {
                results = transactionService.getTransactions(securityUser.getId(), pageable);
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid filter parameter: " + e.getMessage()));
        }

        return ResponseEntity.ok(ApiResponse.success("Filtered transactions", results));
    }
}
