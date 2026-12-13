package com.fintrack.recurring.mapper;

import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.Frequency;
import com.fintrack.recurring.document.RecurringPayment;
import com.fintrack.recurring.dto.RecurringPaymentRequest;
import com.fintrack.recurring.dto.RecurringPaymentResponse;
import com.fintrack.recurring.dto.RecurringPaymentUpdateRequest;
import org.springframework.stereotype.Component;

@Component
public class RecurringPaymentMapper {

    public RecurringPayment toDocument(RecurringPaymentRequest request, String userId) {
        return new RecurringPayment(
                userId,
                request.description(),
                request.amount(),
                Currency.valueOf(request.currency()),
                Frequency.valueOf(request.frequency()),
                request.nextPaymentDate(),
                request.status() != null ? request.status() : "ACTIVE"
        );
    }

    public RecurringPaymentResponse toResponse(RecurringPayment recurringPayment) {
        return new RecurringPaymentResponse(
                recurringPayment.getId(),
                recurringPayment.getUserId(),
                recurringPayment.getDescription(),
                recurringPayment.getAmount(),
                recurringPayment.getCurrency(),
                recurringPayment.getFrequency(),
                recurringPayment.getNextPaymentDate(),
                recurringPayment.getStatus(),
                recurringPayment.getCreatedAt(),
                recurringPayment.getUpdatedAt()
        );
    }

    public void updateDocumentFromRequest(RecurringPayment recurringPayment, RecurringPaymentUpdateRequest request) {
        if (request.description() != null) {
            recurringPayment.setDescription(request.description());
        }
        if (request.amount() != null) {
            recurringPayment.setAmount(request.amount());
        }
        if (request.currency() != null) {
            recurringPayment.setCurrency(Currency.valueOf(request.currency()));
        }
        if (request.frequency() != null) {
            recurringPayment.setFrequency(Frequency.valueOf(request.frequency()));
        }
        if (request.nextPaymentDate() != null) {
            recurringPayment.setNextPaymentDate(request.nextPaymentDate());
        }
        if (request.status() != null) {
            recurringPayment.setStatus(request.status());
        }
        recurringPayment.setUpdatedAt(java.time.Instant.now());
    }
}
