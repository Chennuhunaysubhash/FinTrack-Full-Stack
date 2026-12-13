package com.fintrack.dashboard.service;

import com.fintrack.budget.document.Budget;
import com.fintrack.budget.repository.BudgetRepository;
import com.fintrack.category.document.Category;
import com.fintrack.category.repository.CategoryRepository;
import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.dashboard.dto.BudgetUtilizationResponse;
import com.fintrack.dashboard.dto.CategoryWiseResponse;
import com.fintrack.dashboard.dto.DashboardSummaryResponse;
import com.fintrack.dashboard.dto.MonthlyTrendResponse;
import com.fintrack.dashboard.dto.RecentTransactionResponse;
import com.fintrack.transaction.document.Transaction;
import com.fintrack.transaction.repository.TransactionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.aggregation.ProjectionOperation;
import org.springframework.data.mongodb.core.aggregation.SortOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final MongoTemplate mongoTemplate;

    public DashboardService(TransactionRepository transactionRepository,
                            BudgetRepository budgetRepository,
                            CategoryRepository categoryRepository,
                            MongoTemplate mongoTemplate) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public DashboardSummaryResponse getDashboardSummary(String userId, LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = transactionRepository.findByUserIdAndDateRange(userId, startDate, endDate);

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpenses = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            BigDecimal amount = transaction.getAmount();
            if (amount == null) {
                continue;
            }
            if (transaction.getType() == TransactionType.INCOME) {
                totalIncome = totalIncome.add(amount);
            } else if (transaction.getType() == TransactionType.EXPENSE) {
                totalExpenses = totalExpenses.add(amount);
            }
        }

        BigDecimal netCashFlow = totalIncome.subtract(totalExpenses);
        BigDecimal savingsRate = totalIncome.compareTo(BigDecimal.ZERO) > 0
                ? netCashFlow.divide(totalIncome, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        return new DashboardSummaryResponse(
                totalIncome,
                totalExpenses,
                netCashFlow,
                savingsRate,
                Currency.INR.name(),
                startDate,
                endDate
        );
    }

    public List<MonthlyTrendResponse> getMonthlyTrends(String userId, int months) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(months - 1);

        List<Transaction> transactions = transactionRepository.findByUserIdAndDateRange(userId, startDate, endDate);

        Map<YearMonth, MonthlyData> monthlyData = new HashMap<>();

        for (Transaction transaction : transactions) {
            if (transaction.getTransactionDate() == null || transaction.getAmount() == null) {
                continue;
            }
            YearMonth ym = YearMonth.from(transaction.getTransactionDate());
            monthlyData.computeIfAbsent(ym, k -> new MonthlyData()).add(transaction);
        }

        List<MonthlyTrendResponse> trends = new ArrayList<>();
        YearMonth current = YearMonth.from(startDate);
        YearMonth end = YearMonth.from(endDate);

        while (!current.isAfter(end)) {
            MonthlyData data = monthlyData.get(current);
            BigDecimal income = data != null ? data.income : BigDecimal.ZERO;
            BigDecimal expenses = data != null ? data.expenses : BigDecimal.ZERO;
            trends.add(new MonthlyTrendResponse(
                    current.atDay(1),
                    income,
                    expenses,
                    income.subtract(expenses)
            ));
            current = current.plusMonths(1);
        }

        return trends;
    }

    public List<CategoryWiseResponse> getCategoryWiseExpenses(String userId, LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = transactionRepository.findByUserIdAndExpenseDateRange(userId, startDate, endDate);

        // Fetch all categories (user + system) to resolve category names
        Map<String, String> categoryNameMap = new HashMap<>();
        categoryRepository.findByUserId(userId, org.springframework.data.domain.Pageable.unpaged())
                .getContent()
                .forEach(c -> categoryNameMap.put(c.getId(), c.getName()));
        categoryRepository.findByUserId("system", org.springframework.data.domain.Pageable.unpaged())
                .getContent()
                .forEach(c -> categoryNameMap.put(c.getId(), c.getName()));

        Map<String, CategoryData> categoryData = new HashMap<>();

        for (Transaction transaction : transactions) {
            if (transaction.getType() != TransactionType.EXPENSE || transaction.getAmount() == null) {
                continue;
            }
            String catId = transaction.getCategoryId() != null ? transaction.getCategoryId() : "uncategorized";
            categoryData.computeIfAbsent(catId, k -> new CategoryData()).add(transaction);
        }

        List<CategoryWiseResponse> results = new ArrayList<>();
        for (Map.Entry<String, CategoryData> entry : categoryData.entrySet()) {
            CategoryData data = entry.getValue();
            String categoryName = data.categoryName != null ? data.categoryName
                    : (categoryNameMap.get(entry.getKey()) != null ? categoryNameMap.get(entry.getKey()) : entry.getKey());
            results.add(new CategoryWiseResponse(
                    entry.getKey(),
                    categoryName,
                    TransactionType.EXPENSE,
                    data.totalAmount,
                    data.transactionCount
            ));
        }

        results.sort((a, b) -> b.totalAmount().compareTo(a.totalAmount()));
        return results;
    }

    public List<BudgetUtilizationResponse> getBudgetUtilization(String userId, LocalDate period) {
        List<Budget> budgets = budgetRepository.findByUserIdAndPeriod(userId, period,
                org.springframework.data.domain.Pageable.unpaged()).getContent();

        Map<String, BigDecimal> categorySpent = new HashMap<>();
        for (Budget budget : budgets) {
            if (budget.getCategoryId() != null) {
                BigDecimal spent = calculateSpentForCategory(userId, budget.getCategoryId(), period);
                categorySpent.put(budget.getCategoryId(), spent);
            }
        }

        List<BudgetUtilizationResponse> results = new ArrayList<>();
        for (Budget budget : budgets) {
            BigDecimal spent = budget.getCategoryId() != null
                    ? categorySpent.getOrDefault(budget.getCategoryId(), BigDecimal.ZERO)
                    : calculateSpentForCategory(userId, null, period);
            BigDecimal amount = budget.getAmount();
            BigDecimal remaining = amount.subtract(spent);
            BigDecimal utilization = amount.compareTo(BigDecimal.ZERO) > 0
                    ? spent.divide(amount, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;

            String status = determineStatus(utilization);
            String categoryName = budget.getCategoryId() != null ? getCategoryName(budget.getCategoryId()) : "Overall";

            results.add(new BudgetUtilizationResponse(
                    budget.getId(),
                    budget.getCategoryId(),
                    categoryName,
                    amount,
                    spent,
                    remaining,
                    utilization,
                    status
            ));
        }

        return results;
    }

    public List<RecentTransactionResponse> getRecentTransactions(String userId, int limit) {
        List<Transaction> transactions = transactionRepository.findByUserId(userId,
                org.springframework.data.domain.PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "transactionDate"))).getContent();

        List<RecentTransactionResponse> results = new ArrayList<>();
        for (Transaction transaction : transactions) {
            String categoryName = transaction.getCategoryId() != null ? getCategoryName(transaction.getCategoryId()) : null;
            results.add(new RecentTransactionResponse(
                    transaction.getId(),
                    transaction.getType(),
                    transaction.getAmount(),
                    transaction.getCurrency() != null ? transaction.getCurrency().name() : null,
                    transaction.getCategoryId(),
                    categoryName,
                    transaction.getDescription(),
                    transaction.getTransactionDate()
            ));
        }
        return results;
    }

    private BigDecimal calculateSpentForCategory(String userId, String categoryId, LocalDate period) {
        LocalDate startDate = period;
        LocalDate endDate = period.plusMonths(1);

        List<Transaction> transactions;
        if (categoryId != null) {
            transactions = transactionRepository.findByUserIdAndCategoryIdAndDateRange(
                    userId, categoryId, startDate, endDate);
        } else {
            transactions = transactionRepository.findByUserIdAndExpenseDateRange(userId, startDate, endDate);
        }

        return transactions.stream()
                .map(Transaction::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String determineStatus(BigDecimal utilization) {
        if (utilization.compareTo(BigDecimal.valueOf(100)) >= 0) {
            return "EXCEEDED";
        } else if (utilization.compareTo(BigDecimal.valueOf(90)) >= 0) {
            return "WARNING";
        } else if (utilization.compareTo(BigDecimal.valueOf(80)) >= 0) {
            return "APPROACHING";
        } else {
            return "WITHIN";
        }
    }

    private String getCategoryName(String categoryId) {
        Optional<Category> category = categoryRepository.findById(categoryId);
        return category.map(Category::getName).orElse("Unknown");
    }

    private static class MonthlyData {
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expenses = BigDecimal.ZERO;

        void add(Transaction transaction) {
            BigDecimal amount = transaction.getAmount();
            if (amount == null) {
                return;
            }
            if (transaction.getType() == TransactionType.INCOME) {
                income = income.add(amount);
            } else if (transaction.getType() == TransactionType.EXPENSE) {
                expenses = expenses.add(amount);
            }
        }
    }

    private static class CategoryData {
        BigDecimal totalAmount = BigDecimal.ZERO;
        int transactionCount = 0;
        String categoryName;

        void add(Transaction transaction) {
            BigDecimal amount = transaction.getAmount();
            if (amount != null) {
                totalAmount = totalAmount.add(amount);
            }
            transactionCount++;
        }
    }
}
