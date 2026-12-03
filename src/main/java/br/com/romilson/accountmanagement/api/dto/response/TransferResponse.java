package br.com.romilson.accountmanagement.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponse(
        Long id,
        Long sourceAccountId,
        Long targetAccountId,
        BigDecimal amount,
        LocalDateTime createdAt) {
}
