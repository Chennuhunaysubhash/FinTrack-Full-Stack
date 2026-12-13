package com.fintrack.budget.mapper;

import com.fintrack.budget.document.Budget;
import com.fintrack.budget.dto.BudgetAlert;
import com.fintrack.budget.dto.BudgetRequest;
import com.fintrack.budget.dto.BudgetResponse;
import com.fintrack.budget.dto.BudgetUpdateRequest;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class BudgetMapper {

    public Budget toDocument(BudgetRequest request, String userId) {
        return new Budget(
                userId,
                request.categoryId(),
                request.amount(),
                request.period()
        );
    }

    public BudgetResponse toResponse(Budget budget,
                                     BigDecimal spentAmount,
                                     BigDecimal remainingAmount,
                                     BigDecimal utilizationPercentage,
                                     String status,
                                     List<BudgetAlert> alerts) {
        return new BudgetResponse(
                budget.getId(),
                budget.getUserId(),
                budget.getCategoryId(),
                budget.getAmount(),
                budget.getPeriod(),
                spentAmount,
                remainingAmount,
                utilizationPercentage,
                status,
                alerts,
                budget.getCreatedAt(),
                budget.getUpdatedAt()
        );
    }

    public void updateDocumentFromRequest(Budget budget, BudgetUpdateRequest request) {
        if (request.amount() != null) {
            budget.setAmount(request.amount());
        }
        if (request.categoryId() != null) {
            budget.setCategoryId(request.categoryId());
        }
        if (request.period() != null) {
            budget.setPeriod(request.period());
        }
    }
}
