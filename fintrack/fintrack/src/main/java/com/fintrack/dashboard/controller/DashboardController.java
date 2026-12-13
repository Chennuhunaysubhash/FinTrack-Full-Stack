package com.fintrack.dashboard.controller;

import com.fintrack.dashboard.dto.BudgetUtilizationResponse;
import com.fintrack.dashboard.dto.CategoryWiseResponse;
import com.fintrack.dashboard.dto.DashboardSummaryResponse;
import com.fintrack.dashboard.dto.MonthlyTrendResponse;
import com.fintrack.dashboard.dto.RecentTransactionResponse;
import com.fintrack.dashboard.service.DashboardService;
import com.fintrack.common.dto.ApiResponse;
import com.fintrack.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Dashboard", description = "Financial analytics and summary data")
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Operation(
            summary = "Get dashboard summary",
            description = "Retrieves dashboard summary with total income, expenses, net cash flow, and savings rate",
            tags = {"Dashboard"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse> getDashboardSummary(@AuthenticationPrincipal SecurityUser securityUser,
                                                            @Parameter(description = "Start date (YYYY-MM-DD)", example = "2026-12-01")
                                                               @RequestParam(required = false) String startDate,
                                                            @Parameter(description = "End date (YYYY-MM-DD)", example = "2026-12-31")
                                                               @RequestParam(required = false) String endDate) {
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().withDayOfMonth(1);
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();

        DashboardSummaryResponse summary = dashboardService.getDashboardSummary(securityUser.getId(), start, end);
        return ResponseEntity.ok(ApiResponse.success("Dashboard summary retrieved", summary));
    }

    @Operation(
            summary = "Get monthly trends",
            description = "Retrieves monthly income and expense trends for the last N months",
            tags = {"Dashboard"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/monthly")
    public ResponseEntity<ApiResponse> getMonthlyTrends(@AuthenticationPrincipal SecurityUser securityUser,
                                                         @Parameter(description = "Number of months (default: 6)", example = "6")
                                                            @RequestParam(defaultValue = "6") int months) {
        List<MonthlyTrendResponse> trends = dashboardService.getMonthlyTrends(securityUser.getId(), months);
        return ResponseEntity.ok(ApiResponse.success("Monthly trends retrieved", trends));
    }

    @Operation(
            summary = "Get category-wise expenses",
            description = "Retrieves expense breakdown by category for a date range",
            tags = {"Dashboard"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/category-wise")
    public ResponseEntity<ApiResponse> getCategoryWiseExpenses(@AuthenticationPrincipal SecurityUser securityUser,
                                                                @Parameter(description = "Start date (YYYY-MM-DD)", example = "2026-12-01")
                                                                   @RequestParam(required = false) String startDate,
                                                                @Parameter(description = "End date (YYYY-MM-DD)", example = "2026-12-31")
                                                                   @RequestParam(required = false) String endDate) {
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().withDayOfMonth(1);
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();

        List<CategoryWiseResponse> categories = dashboardService.getCategoryWiseExpenses(securityUser.getId(), start, end);
        return ResponseEntity.ok(ApiResponse.success("Category-wise expenses retrieved", categories));
    }

    @Operation(
            summary = "Get budget utilization",
            description = "Retrieves budget utilization data with spent/remaining amounts and status",
            tags = {"Dashboard"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/budget-utilization")
    public ResponseEntity<ApiResponse> getBudgetUtilization(@AuthenticationPrincipal SecurityUser securityUser,
                                                             @Parameter(description = "Period date (YYYY-MM-DD)", example = "2026-12-01")
                                                                @RequestParam(required = false) String period) {
        LocalDate periodDate = period != null ? LocalDate.parse(period) : LocalDate.now().withDayOfMonth(1);

        List<BudgetUtilizationResponse> utilization = dashboardService.getBudgetUtilization(securityUser.getId(), periodDate);
        return ResponseEntity.ok(ApiResponse.success("Budget utilization retrieved", utilization));
    }

    @Operation(
            summary = "Get recent transactions",
            description = "Retrieves the most recent transactions for the authenticated user",
            tags = {"Dashboard"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/recent-transactions")
    public ResponseEntity<ApiResponse> getRecentTransactions(@AuthenticationPrincipal SecurityUser securityUser,
                                                              @Parameter(description = "Number of transactions (default: 10)", example = "10")
                                                                   @RequestParam(defaultValue = "10") int limit) {
        List<RecentTransactionResponse> transactions = dashboardService.getRecentTransactions(securityUser.getId(), limit);
        return ResponseEntity.ok(ApiResponse.success("Recent transactions retrieved", transactions));
    }
}
