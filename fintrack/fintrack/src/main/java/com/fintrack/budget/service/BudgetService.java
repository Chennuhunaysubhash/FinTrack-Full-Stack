package com.fintrack.budget.service;

import com.fintrack.budget.document.Budget;
import com.fintrack.budget.dto.BudgetAlert;
import com.fintrack.budget.dto.BudgetRequest;
import com.fintrack.budget.dto.BudgetResponse;
import com.fintrack.budget.dto.BudgetUpdateRequest;
import com.fintrack.budget.mapper.BudgetMapper;
import com.fintrack.budget.repository.BudgetRepository;
import com.fintrack.transaction.document.Transaction;
import com.fintrack.transaction.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BudgetService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal THRESHOLD_80 = BigDecimal.valueOf(80);
    private static final BigDecimal THRESHOLD_90 = BigDecimal.valueOf(90);
    private static final BigDecimal THRESHOLD_100 = BigDecimal.valueOf(100);

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetMapper budgetMapper;

    public BudgetService(BudgetRepository budgetRepository,
                         TransactionRepository transactionRepository,
                         BudgetMapper budgetMapper) {
        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
        this.budgetMapper = budgetMapper;
    }

    public BudgetResponse createBudget(BudgetRequest request, String userId) {
        if (budgetRepository.existsByUserIdAndCategoryIdAndPeriod(
                userId, request.categoryId(), request.period())) {
            throw new IllegalArgumentException(
                    "A budget already exists for this category and period");
        }

        Budget budget = budgetMapper.toDocument(request, userId);
        Budget saved = budgetRepository.save(budget);
        return buildBudgetResponse(saved, userId);
    }

    public Optional<BudgetResponse> getBudget(String id, String userId) {
        return budgetRepository.findByIdAndUserId(id, userId)
                .map(budget -> buildBudgetResponse(budget, userId));
    }

    public Page<BudgetResponse> getBudgets(String userId, Pageable pageable) {
        return budgetRepository.findByUserId(userId, pageable)
                .map(budget -> buildBudgetResponse(budget, userId));
    }

    public Page<BudgetResponse> getBudgetsByCategory(String userId, String categoryId, Pageable pageable) {
        return budgetRepository.findByUserIdAndCategoryId(userId, categoryId, pageable)
                .map(budget -> buildBudgetResponse(budget, userId));
    }

    public Page<BudgetResponse> getBudgetsByPeriod(String userId, LocalDate period, Pageable pageable) {
        return budgetRepository.findByUserIdAndPeriod(userId, period, pageable)
                .map(budget -> buildBudgetResponse(budget, userId));
    }

    public Optional<BudgetResponse> updateBudget(String id, String userId, BudgetUpdateRequest request) {
        Optional<Budget> existing = budgetRepository.findByIdAndUserId(id, userId);
        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Budget budget = existing.get();

        String newCategoryId = request.categoryId() != null ? request.categoryId() : budget.getCategoryId();
        LocalDate newPeriod = request.period() != null ? request.period() : budget.getPeriod();

        if ((!newCategoryId.equals(budget.getCategoryId()) || !newPeriod.equals(budget.getPeriod()))
                && budgetRepository.existsByUserIdAndCategoryIdAndPeriod(userId, newCategoryId, newPeriod)) {
            throw new IllegalArgumentException(
                    "A budget already exists for this category and period");
        }

        BigDecimal newAmount = request.amount() != null ? request.amount() : budget.getAmount();

        if (request.amount() != null) {
            budget.setAmount(newAmount);
        }
        if (request.categoryId() != null) {
            budget.setCategoryId(newCategoryId);
        }
        if (request.period() != null) {
            budget.setPeriod(newPeriod);
        }

        Budget saved = budgetRepository.save(budget);
        return Optional.of(buildBudgetResponse(saved, userId));
    }

    public boolean deleteBudget(String id, String userId) {
        if (!budgetRepository.existsByIdAndUserId(id, userId)) {
            return false;
        }
        budgetRepository.deleteByIdAndUserId(id, userId);
        return true;
    }

    public boolean budgetExists(String id, String userId) {
        return budgetRepository.existsByIdAndUserId(id, userId);
    }

    public BudgetSummary getBudgetSummary(String userId) {
        List<Budget> budgets = budgetRepository.findByUserId(userId, org.springframework.data.domain.Pageable.unpaged()).getContent();

        BigDecimal totalBudgeted = BigDecimal.ZERO;
        BigDecimal totalSpent = BigDecimal.ZERO;
        int exceededCount = 0;
        int alertCount = 0;

        for (Budget budget : budgets) {
            BigDecimal spent = calculateSpentAmount(userId, budget.getCategoryId(), budget.getPeriod());
            BigDecimal amount = budget.getAmount();
            totalBudgeted = totalBudgeted.add(amount);
            totalSpent = totalSpent.add(spent);

            if (amount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal utilization = spent.divide(amount, 4, RoundingMode.HALF_UP).multiply(HUNDRED);
                if (utilization.compareTo(THRESHOLD_100) >= 0) {
                    exceededCount++;
                }
                if (utilization.compareTo(THRESHOLD_80) >= 0) {
                    alertCount++;
                }
            }
        }

        return new BudgetSummary(
                budgets.size(),
                totalBudgeted,
                totalSpent,
                totalBudgeted.subtract(totalSpent),
                exceededCount,
                alertCount
        );
    }

    public List<BudgetAlert> getBudgetAlerts(String userId) {
        List<Budget> budgets = budgetRepository.findByUserId(userId, org.springframework.data.domain.Pageable.unpaged()).getContent();
        List<BudgetAlert> alerts = new ArrayList<>();

        for (Budget budget : budgets) {
            BigDecimal spent = calculateSpentAmount(userId, budget.getCategoryId(), budget.getPeriod());
            BigDecimal amount = budget.getAmount();

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal utilization = spent.divide(amount, 4, RoundingMode.HALF_UP).multiply(HUNDRED);

            if (utilization.compareTo(THRESHOLD_100) >= 0) {
                alerts.add(new BudgetAlert(
                        THRESHOLD_100,
                        "EXCEEDED",
                        "Budget exceeded for period " + budget.getPeriod()
                                + (budget.getCategoryId() != null ? " (category: " + budget.getCategoryId() + ")" : "")
                                + ". Utilization: " + utilization.stripTrailingZeros().toPlainString() + "%"
                ));
            } else if (utilization.compareTo(THRESHOLD_90) >= 0) {
                alerts.add(new BudgetAlert(
                        THRESHOLD_90,
                        "WARNING",
                        "Budget warning for period " + budget.getPeriod()
                                + (budget.getCategoryId() != null ? " (category: " + budget.getCategoryId() + ")" : "")
                                + ". Utilization: " + utilization.stripTrailingZeros().toPlainString() + "%"
                ));
            } else if (utilization.compareTo(THRESHOLD_80) >= 0) {
                alerts.add(new BudgetAlert(
                        THRESHOLD_80,
                        "INFORMATIONAL",
                        "Budget alert for period " + budget.getPeriod()
                                + (budget.getCategoryId() != null ? " (category: " + budget.getCategoryId() + ")" : "")
                                + ". Utilization: " + utilization.stripTrailingZeros().toPlainString() + "%"
                ));
            }
        }

        return alerts;
    }

    private BudgetResponse buildBudgetResponse(Budget budget, String userId) {
        BigDecimal spent = calculateSpentAmount(userId, budget.getCategoryId(), budget.getPeriod());
        BigDecimal amount = budget.getAmount();
        BigDecimal remaining = amount.subtract(spent);
        BigDecimal utilization = amount.compareTo(BigDecimal.ZERO) > 0
                ? spent.divide(amount, 4, RoundingMode.HALF_UP).multiply(HUNDRED)
                : BigDecimal.ZERO;

        String status = determineStatus(utilization);
        List<BudgetAlert> alerts = buildAlerts(budget, utilization);

        return budgetMapper.toResponse(budget, spent, remaining, utilization, status, alerts);
    }

    private BigDecimal calculateSpentAmount(String userId, String categoryId, LocalDate period) {
        LocalDate startDate = period;
        LocalDate endDate = period.plusMonths(1);

        List<Transaction> transactions;
        if (categoryId != null) {
            transactions = transactionRepository.findByUserIdAndCategoryIdAndDateRange(
                    userId, categoryId, startDate, endDate);
        } else {
            transactions = transactionRepository.findByUserIdAndDateRange(
                    userId, startDate, endDate);
        }

        return transactions.stream()
                .map(Transaction::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String determineStatus(BigDecimal utilization) {
        if (utilization.compareTo(THRESHOLD_100) >= 0) {
            return "EXCEEDED";
        } else if (utilization.compareTo(THRESHOLD_90) >= 0) {
            return "WARNING";
        } else if (utilization.compareTo(THRESHOLD_80) >= 0) {
            return "APPROACHING";
        } else {
            return "WITHIN";
        }
    }

    private List<BudgetAlert> buildAlerts(Budget budget, BigDecimal utilization) {
        List<BudgetAlert> alerts = new ArrayList<>();

        if (utilization.compareTo(THRESHOLD_100) >= 0) {
            alerts.add(new BudgetAlert(
                    THRESHOLD_100,
                    "EXCEEDED",
                    "Budget exceeded for period " + budget.getPeriod()
                            + (budget.getCategoryId() != null ? " (category: " + budget.getCategoryId() + ")" : "")
                            + ". Utilization: " + utilization.stripTrailingZeros().toPlainString() + "%"
            ));
        } else if (utilization.compareTo(THRESHOLD_90) >= 0) {
            alerts.add(new BudgetAlert(
                    THRESHOLD_90,
                    "WARNING",
                    "Budget warning for period " + budget.getPeriod()
                            + (budget.getCategoryId() != null ? " (category: " + budget.getCategoryId() + ")" : "")
                            + ". Utilization: " + utilization.stripTrailingZeros().toPlainString() + "%"
            ));
        } else if (utilization.compareTo(THRESHOLD_80) >= 0) {
            alerts.add(new BudgetAlert(
                    THRESHOLD_80,
                    "INFORMATIONAL",
                    "Budget alert for period " + budget.getPeriod()
                            + (budget.getCategoryId() != null ? " (category: " + budget.getCategoryId() + ")" : "")
                            + ". Utilization: " + utilization.stripTrailingZeros().toPlainString() + "%"
            ));
        }

        return alerts;
    }

    public record BudgetSummary(
            int totalBudgets,
            BigDecimal totalBudgetedAmount,
            BigDecimal totalSpentAmount,
            BigDecimal totalRemainingAmount,
            int exceededBudgetsCount,
            int alertCount
    ) {
    }
}
