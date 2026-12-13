package com.fintrack.dashboard.service;

import com.fintrack.budget.document.Budget;
import com.fintrack.budget.repository.BudgetRepository;
import com.fintrack.category.document.Category;
import com.fintrack.category.repository.CategoryRepository;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.dashboard.dto.BudgetUtilizationResponse;
import com.fintrack.dashboard.dto.CategoryWiseResponse;
import com.fintrack.dashboard.dto.DashboardSummaryResponse;
import com.fintrack.dashboard.dto.MonthlyTrendResponse;
import com.fintrack.dashboard.dto.RecentTransactionResponse;
import com.fintrack.transaction.document.Transaction;
import com.fintrack.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DashboardServiceTest {

    private TransactionRepository transactionRepository;
    private BudgetRepository budgetRepository;
    private CategoryRepository categoryRepository;
    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {
        transactionRepository = mock(TransactionRepository.class);
        budgetRepository = mock(BudgetRepository.class);
        categoryRepository = mock(CategoryRepository.class);
        dashboardService = new DashboardService(transactionRepository, budgetRepository, categoryRepository, null);
    }

    @Test
    void getDashboardSummary_shouldCalculateTotals() {
        String userId = "user1";
        LocalDate startDate = LocalDate.of(2026, 12, 1);
        LocalDate endDate = LocalDate.of(2026, 12, 31);

        Transaction incomeTxn = new Transaction(userId, TransactionType.INCOME,
                new BigDecimal("75000.00"), null, "cat1", "Salary", null, LocalDate.of(2026, 12, 10));
        Transaction expenseTxn = new Transaction(userId, TransactionType.EXPENSE,
                new BigDecimal("32000.00"), null, "cat2", "Rent", null, LocalDate.of(2026, 12, 15));
        incomeTxn.setId("txn1");
        expenseTxn.setId("txn2");

        when(transactionRepository.findByUserIdAndDateRange(userId, startDate, endDate))
                .thenReturn(List.of(incomeTxn, expenseTxn));

        DashboardSummaryResponse response = dashboardService.getDashboardSummary(userId, startDate, endDate);

        assertNotNull(response);
        assertEquals(new BigDecimal("75000.00"), response.totalIncome());
        assertEquals(new BigDecimal("32000.00"), response.totalExpenses());
        assertEquals(new BigDecimal("43000.00"), response.netCashFlow());
        assertTrue(response.savingsRate().compareTo(new BigDecimal("57.00")) >= 0);
    }

    @Test
    void getDashboardSummary_noTransactions_shouldReturnZeros() {
        String userId = "user1";
        LocalDate startDate = LocalDate.of(2026, 12, 1);
        LocalDate endDate = LocalDate.of(2026, 12, 31);

        when(transactionRepository.findByUserIdAndDateRange(userId, startDate, endDate))
                .thenReturn(List.of());

        DashboardSummaryResponse response = dashboardService.getDashboardSummary(userId, startDate, endDate);

        assertNotNull(response);
        assertEquals(BigDecimal.ZERO, response.totalIncome());
        assertEquals(BigDecimal.ZERO, response.totalExpenses());
        assertEquals(BigDecimal.ZERO, response.netCashFlow());
        assertEquals(BigDecimal.ZERO, response.savingsRate());
    }

    @Test
    void getMonthlyTrends_shouldReturnTrends() {
        String userId = "user1";
        int months = 3;
        Transaction incomeTxn = new Transaction(userId, TransactionType.INCOME,
                new BigDecimal("75000.00"), null, null, "Salary", null, LocalDate.of(2026, 12, 10));
        Transaction expenseTxn = new Transaction(userId, TransactionType.EXPENSE,
                new BigDecimal("32000.00"), null, null, "Rent", null, LocalDate.of(2026, 12, 15));
        incomeTxn.setId("txn1");
        expenseTxn.setId("txn2");

        LocalDate startDate = LocalDate.of(2026, 10, 1);
        LocalDate endDate = LocalDate.of(2026, 12, 31);
        when(transactionRepository.findByUserIdAndDateRange(userId, startDate, endDate))
                .thenReturn(List.of(incomeTxn, expenseTxn));

        List<MonthlyTrendResponse> trends = dashboardService.getMonthlyTrends(userId, months);

        assertNotNull(trends);
        assertEquals(3, trends.size());
    }

    @Test
    void getCategoryWiseExpenses_shouldReturnCategoryBreakdown() {
        String userId = "user1";
        LocalDate startDate = LocalDate.of(2026, 12, 1);
        LocalDate endDate = LocalDate.of(2026, 12, 31);
        Transaction expenseTxn = new Transaction(userId, TransactionType.EXPENSE,
                new BigDecimal("1500.00"), null, "cat1", "Food", null, LocalDate.of(2026, 12, 10));
        expenseTxn.setId("txn1");

        when(transactionRepository.findByUserIdAndExpenseDateRange(userId, startDate, endDate))
                .thenReturn(List.of(expenseTxn));
        when(categoryRepository.findById("cat1")).thenReturn(Optional.of(
                new Category(userId, TransactionType.EXPENSE, "Food", "Food expenses", false)));

        List<CategoryWiseResponse> result = dashboardService.getCategoryWiseExpenses(userId, startDate, endDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("cat1", result.get(0).categoryName());
        assertEquals(new BigDecimal("1500.00"), result.get(0).totalAmount());
        assertEquals(1, result.get(0).transactionCount());
    }

    @Test
    void getBudgetUtilization_shouldReturnUtilizationData() {
        String userId = "user1";
        LocalDate period = LocalDate.of(2026, 12, 1);
        Budget budget = new Budget(userId, "cat1", new BigDecimal("5000.00"), period);
        budget.setId("budget1");

        when(budgetRepository.findByUserIdAndPeriod(userId, period, Pageable.unpaged()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(budget)));
        when(transactionRepository.findByUserIdAndCategoryIdAndDateRange(userId, "cat1", period, period.plusMonths(1)))
                .thenReturn(List.of());
        when(categoryRepository.findById("cat1")).thenReturn(Optional.of(
                new Category(userId, TransactionType.EXPENSE, "Food", "Food expenses", false)));

        List<BudgetUtilizationResponse> result = dashboardService.getBudgetUtilization(userId, period);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("budget1", result.get(0).budgetId());
        assertEquals(new BigDecimal("5000.00"), result.get(0).budgetAmount());
        assertEquals("WITHIN", result.get(0).status());
    }

    @Test
    void getRecentTransactions_shouldReturnRecent() {
        String userId = "user1";
        int limit = 5;
        Transaction txn = new Transaction(userId, TransactionType.EXPENSE,
                new BigDecimal("1500.00"), null, null, "Food", null, LocalDate.of(2026, 12, 10));
        txn.setId("txn1");

        org.springframework.data.domain.Page<Transaction> page = new org.springframework.data.domain.PageImpl<>(
                List.of(txn), org.springframework.data.domain.PageRequest.of(0, limit), 1);

        when(transactionRepository.findByUserId(eq(userId), any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(page);

        List<RecentTransactionResponse> result = dashboardService.getRecentTransactions(userId, limit);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("txn1", result.get(0).id());
    }
}
