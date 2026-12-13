package com.fintrack.budget.controller;

import com.fintrack.budget.dto.BudgetAlert;
import com.fintrack.budget.dto.BudgetRequest;
import com.fintrack.budget.dto.BudgetResponse;
import com.fintrack.budget.dto.BudgetUpdateRequest;
import com.fintrack.budget.service.BudgetService;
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
import java.util.List;

@Tag(name = "Budgets", description = "Monthly and category-based budget management with alerts")
@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @Operation(
            summary = "Create a budget",
            description = "Creates a new monthly or category-based budget",
            tags = {"Budgets"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Budget created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed or duplicate budget"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token")
    })
    @PostMapping
    public ResponseEntity<ApiResponse> createBudget(@AuthenticationPrincipal SecurityUser securityUser,
                                                     @Parameter(description = "Budget details", required = true)
                                                     @Valid @RequestBody BudgetRequest request) {
        try {
            BudgetResponse response = budgetService.createBudget(request, securityUser.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Budget created successfully", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @Operation(
            summary = "List budgets",
            description = "Retrieves a paginated list of the authenticated user's budgets",
            tags = {"Budgets"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping
    public ResponseEntity<ApiResponse> getBudgets(@AuthenticationPrincipal SecurityUser securityUser,
                                                   @PageableDefault(size = 20) Pageable pageable) {
        Page<BudgetResponse> budgets = budgetService.getBudgets(securityUser.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success("Budgets retrieved", budgets));
    }

    @Operation(
            summary = "Get a budget by ID",
            description = "Retrieves a specific budget by its ID",
            tags = {"Budgets"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Budget retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Budget not found or access denied")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getBudget(@AuthenticationPrincipal SecurityUser securityUser,
                                                  @Parameter(description = "Budget ID", example = "507f1f77bcf86cd799439014")
                                                   @PathVariable String id) {
        return budgetService.getBudget(id, securityUser.getId())
                .map(budget -> ResponseEntity.ok(ApiResponse.success("Budget retrieved", budget)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Budget not found or access denied")));
    }

    @Operation(
            summary = "Update a budget",
            description = "Updates an existing budget",
            tags = {"Budgets"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Budget updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed or duplicate budget"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Budget not found or access denied")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateBudget(@AuthenticationPrincipal SecurityUser securityUser,
                                                     @Parameter(description = "Budget ID", example = "507f1f77bcf86cd799439014")
                                                      @PathVariable String id,
                                                     @Parameter(description = "Updated budget details", required = true)
                                                      @Valid @RequestBody BudgetUpdateRequest request) {
        try {
            return budgetService.updateBudget(id, securityUser.getId(), request)
                    .map(budget -> ResponseEntity.ok(ApiResponse.success("Budget updated", budget)))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(ApiResponse.error("Budget not found or access denied")));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @Operation(
            summary = "Delete a budget",
            description = "Deletes a budget",
            tags = {"Budgets"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Budget deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Budget not found or access denied")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteBudget(@AuthenticationPrincipal SecurityUser securityUser,
                                                     @Parameter(description = "Budget ID", example = "507f1f77bcf86cd799439014")
                                                      @PathVariable String id) {
        try {
            boolean deleted = budgetService.deleteBudget(id, securityUser.getId());
            if (deleted) {
                return ResponseEntity.ok(ApiResponse.success("Budget deleted successfully"));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Budget not found or access denied"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @Operation(
            summary = "Get budget summary",
            description = "Retrieves overall budget summary with total budgeted, spent, and remaining amounts",
            tags = {"Budgets"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse> getBudgetSummary(@AuthenticationPrincipal SecurityUser securityUser) {
        BudgetService.BudgetSummary summary = budgetService.getBudgetSummary(securityUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Budget summary retrieved", summary));
    }

    @Operation(
            summary = "Get budget alerts",
            description = "Retrieves budget alerts at 80%, 90%, and 100% utilization thresholds",
            tags = {"Budgets"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/alerts")
    public ResponseEntity<ApiResponse> getBudgetAlerts(@AuthenticationPrincipal SecurityUser securityUser) {
        List<BudgetAlert> alerts = budgetService.getBudgetAlerts(securityUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Budget alerts retrieved", alerts));
    }

    @Operation(
            summary = "Get budgets by category",
            description = "Retrieves budgets for a specific category",
            tags = {"Budgets"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse> getBudgetsByCategory(@AuthenticationPrincipal SecurityUser securityUser,
                                                             @Parameter(description = "Category ID", example = "507f1f77bcf86cd799439012")
                                                              @PathVariable String categoryId,
                                                             @PageableDefault(size = 20) Pageable pageable) {
        Page<BudgetResponse> budgets = budgetService.getBudgetsByCategory(securityUser.getId(), categoryId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Budgets retrieved", budgets));
    }

    @Operation(
            summary = "Get budgets by period",
            description = "Retrieves budgets for a specific period (first day of month)",
            tags = {"Budgets"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/period/{period}")
    public ResponseEntity<ApiResponse> getBudgetsByPeriod(@AuthenticationPrincipal SecurityUser securityUser,
                                                           @Parameter(description = "Period date (YYYY-MM-DD)", example = "2026-12-01")
                                                            @PathVariable LocalDate period,
                                                           @PageableDefault(size = 20) Pageable pageable) {
        Page<BudgetResponse> budgets = budgetService.getBudgetsByPeriod(securityUser.getId(), period, pageable);
        return ResponseEntity.ok(ApiResponse.success("Budgets retrieved", budgets));
    }
}
