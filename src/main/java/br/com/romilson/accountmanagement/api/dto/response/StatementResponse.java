package br.com.romilson.accountmanagement.api.dto.response;

import br.com.romilson.accountmanagement.core.model.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StatementResponse(
        Long transactionId,
        TransactionType type,
        Long accountTransactedWith,
        BigDecimal amount,
        LocalDateTime createdAt) {
}
