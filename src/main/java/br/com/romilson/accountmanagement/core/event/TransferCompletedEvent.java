package br.com.romilson.accountmanagement.core.event;

import br.com.romilson.accountmanagement.core.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferCompletedEvent(
        Long transactionId,
        Long sourceAccountId,
        Long targetAccountId,
        BigDecimal amount,
        LocalDateTime createdAt) {

    public static TransferCompletedEvent from(Transaction transaction) {
        return new TransferCompletedEvent(
                transaction.getId(),
                transaction.getSourceAccountId(),
                transaction.getTargetAccountId(),
                transaction.getAmount(),
                transaction.getCreatedAt());
    }
}
