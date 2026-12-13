package com.fintrack.transaction.mapper;

import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.transaction.document.Transaction;
import com.fintrack.transaction.dto.TransactionRequest;
import com.fintrack.transaction.dto.TransactionResponse;
import com.fintrack.transaction.dto.TransactionUpdateRequest;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public Transaction toDocument(TransactionRequest request, String userId) {
        return new Transaction(
                userId,
                TransactionType.valueOf(request.type()),
                request.amount(),
                Currency.valueOf(request.currency()),
                request.categoryId(),
                request.description(),
                request.paymentMethod(),
                request.transactionDate()
        );
    }

    public TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getUserId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getCategoryId(),
                transaction.getDescription(),
                transaction.getPaymentMethod(),
                transaction.getTransactionDate(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt()
        );
    }

    public void updateDocumentFromRequest(Transaction transaction, TransactionUpdateRequest request) {
        if (request.type() != null) {
            transaction.setType(request.type());
        }
        if (request.amount() != null) {
            transaction.setAmount(request.amount());
        }
        if (request.currency() != null) {
            transaction.setCurrency(Currency.valueOf(request.currency()));
        }
        if (request.categoryId() != null) {
            transaction.setCategoryId(request.categoryId());
        }
        if (request.description() != null) {
            transaction.setDescription(request.description());
        }
        if (request.paymentMethod() != null) {
            transaction.setPaymentMethod(request.paymentMethod());
        }
        if (request.transactionDate() != null) {
            transaction.setTransactionDate(request.transactionDate());
        }
        transaction.setUpdatedAt(java.time.Instant.now());
    }
}
