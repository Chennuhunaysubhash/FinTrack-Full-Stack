package com.fintrack.budget.service;

import com.fintrack.budget.dto.BudgetRequest;
import com.fintrack.budget.dto.BudgetResponse;
import com.fintrack.budget.dto.BudgetUpdateRequest;
import com.fintrack.budget.document.Budget;
import com.fintrack.budget.mapper.BudgetMapper;
import com.fintrack.budget.repository.BudgetRepository;
import com.fintrack.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class BudgetServiceTest {

    private BudgetRepository budgetRepository;
    private TransactionRepository transactionRepository;
    private BudgetMapper budgetMapper;
    private BudgetService budgetService;

    @BeforeEach
    void setUp() {
        budgetRepository = mock(BudgetRepository.class);
        transactionRepository = mock(TransactionRepository.class);
        budgetMapper = mock(BudgetMapper.class);
        budgetService = new BudgetService(budgetRepository, transactionRepository, budgetMapper);
    }

    @Test
    void createBudget_shouldCreateAndReturnResponse() {
        String userId = "user1";
        BudgetRequest request = new BudgetRequest(
                new BigDecimal("5000.00"),
                "cat1",
                LocalDate.of(2026, 12, 1)
        );
        Budget document = new Budget(userId, "cat1", new BigDecimal("5000.00"), LocalDate.of(2026, 12, 1));
        document.setId("budget1");
        Budget saved = new Budget(userId, "cat1", new BigDecimal("5000.00"), LocalDate.of(2026, 12, 1));
        saved.setId("budget1");

        when(budgetRepository.existsByUserIdAndCategoryIdAndPeriod(userId, "cat1", LocalDate.of(2026, 12, 1)))
                .thenReturn(false);
        when(budgetMapper.toDocument(request, userId)).thenReturn(document);
        when(budgetRepository.save(document)).thenReturn(saved);
        when(budgetMapper.toResponse(any(), any(), any(), any(), any(), any()))
                .thenReturn(new BudgetResponse("budget1", userId, "cat1",
                        new BigDecimal("5000.00"), LocalDate.of(2026, 12, 1),
                        BigDecimal.ZERO, new BigDecimal("5000.00"), BigDecimal.ZERO,
                        "WITHIN", List.of(), null, null));

        BudgetResponse response = budgetService.createBudget(request, userId);

        assertNotNull(response);
        assertEquals("budget1", response.id());
        assertEquals(userId, response.userId());
        verify(budgetRepository).save(document);
    }

    @Test
    void createBudget_shouldThrowWhenDuplicateExists() {
        String userId = "user1";
        BudgetRequest request = new BudgetRequest(
                new BigDecimal("5000.00"),
                "cat1",
                LocalDate.of(2026, 12, 1)
        );

        when(budgetRepository.existsByUserIdAndCategoryIdAndPeriod(userId, "cat1", LocalDate.of(2026, 12, 1)))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> budgetService.createBudget(request, userId));
    }

    @Test
    void getBudget_shouldReturnBudgetWhenOwner() {
        String userId = "user1";
        String budgetId = "budget1";
        Budget document = new Budget(userId, "cat1", new BigDecimal("5000.00"), LocalDate.of(2026, 12, 1));
        document.setId(budgetId);

        when(budgetRepository.findByIdAndUserId(budgetId, userId)).thenReturn(Optional.of(document));
        when(budgetMapper.toResponse(any(), any(), any(), any(), any(), any()))
                .thenReturn(new BudgetResponse(budgetId, userId, "cat1",
                        new BigDecimal("5000.00"), LocalDate.of(2026, 12, 1),
                        BigDecimal.ZERO, new BigDecimal("5000.00"), BigDecimal.ZERO,
                        "WITHIN", List.of(), null, null));

        Optional<BudgetResponse> result = budgetService.getBudget(budgetId, userId);

        assertTrue(result.isPresent());
        assertEquals(budgetId, result.get().id());
    }

    @Test
    void getBudget_shouldReturnEmptyWhenNotOwner() {
        String userId = "user1";
        String budgetId = "budget1";

        when(budgetRepository.findByIdAndUserId(budgetId, userId)).thenReturn(Optional.empty());

        Optional<BudgetResponse> result = budgetService.getBudget(budgetId, userId);

        assertFalse(result.isPresent());
    }

    @Test
    void getBudgets_shouldReturnPageForUser() {
        String userId = "user1";
        Pageable pageable = PageRequest.of(0, 20);
        Budget document = new Budget(userId, "cat1", new BigDecimal("5000.00"), LocalDate.of(2026, 12, 1));
        document.setId("budget1");
        Page<Budget> page = new PageImpl<>(List.of(document), pageable, 1);

        when(budgetRepository.findByUserId(userId, pageable)).thenReturn(page);
        when(budgetMapper.toResponse(any(), any(), any(), any(), any(), any()))
                .thenReturn(new BudgetResponse("budget1", userId, "cat1",
                        new BigDecimal("5000.00"), LocalDate.of(2026, 12, 1),
                        BigDecimal.ZERO, new BigDecimal("5000.00"), BigDecimal.ZERO,
                        "WITHIN", List.of(), null, null));

        Page<BudgetResponse> result = budgetService.getBudgets(userId, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        verify(budgetRepository).findByUserId(userId, pageable);
    }

    @Test
    void updateBudget_shouldUpdateAndReturnResponse() {
        String userId = "user1";
        String budgetId = "budget1";
        Budget existing = new Budget(userId, "cat1", new BigDecimal("5000.00"), LocalDate.of(2026, 12, 1));
        existing.setId(budgetId);

        BudgetUpdateRequest request = new BudgetUpdateRequest(
                new BigDecimal("6000.00"),
                "cat1",
                LocalDate.of(2026, 12, 1)
        );
        Budget updated = new Budget(userId, "cat1", new BigDecimal("6000.00"), LocalDate.of(2026, 12, 1));
        updated.setId(budgetId);

        when(budgetRepository.findByIdAndUserId(budgetId, userId)).thenReturn(Optional.of(existing));
        when(budgetRepository.save(any(Budget.class))).thenReturn(updated);
        when(budgetMapper.toResponse(any(), any(), any(), any(), any(), any()))
                .thenReturn(new BudgetResponse(budgetId, userId, "cat1",
                        new BigDecimal("6000.00"), LocalDate.of(2026, 12, 1),
                        BigDecimal.ZERO, new BigDecimal("6000.00"), BigDecimal.ZERO,
                        "WITHIN", List.of(), null, null));

        Optional<BudgetResponse> result = budgetService.updateBudget(budgetId, userId, request);

        assertTrue(result.isPresent());
        assertEquals(new BigDecimal("6000.00"), result.get().amount());
    }

    @Test
    void updateBudget_shouldReturnEmptyWhenNotOwner() {
        String userId = "user1";
        String budgetId = "budget1";

        when(budgetRepository.findByIdAndUserId(budgetId, userId)).thenReturn(Optional.empty());

        Optional<BudgetResponse> result = budgetService.updateBudget(budgetId, userId, null);

        assertFalse(result.isPresent());
    }

    @Test
    void deleteBudget_shouldReturnTrueWhenDeleted() {
        String userId = "user1";
        String budgetId = "budget1";

        when(budgetRepository.existsByIdAndUserId(budgetId, userId)).thenReturn(true);

        boolean result = budgetService.deleteBudget(budgetId, userId);

        assertTrue(result);
        verify(budgetRepository).deleteByIdAndUserId(budgetId, userId);
    }

    @Test
    void deleteBudget_shouldReturnFalseWhenNotOwner() {
        String userId = "user1";
        String budgetId = "budget1";

        when(budgetRepository.existsByIdAndUserId(budgetId, userId)).thenReturn(false);

        boolean result = budgetService.deleteBudget(budgetId, userId);

        assertFalse(result);
        verify(budgetRepository, never()).deleteByIdAndUserId(anyString(), anyString());
    }

    @Test
    void budgetExists_shouldReturnTrueWhenExists() {
        String userId = "user1";
        String budgetId = "budget1";

        when(budgetRepository.existsByIdAndUserId(budgetId, userId)).thenReturn(true);

        assertTrue(budgetService.budgetExists(budgetId, userId));
    }
}
