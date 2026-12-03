package br.com.romilson.accountmanagement.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(
        Long id,
        String name,
        String document,
        BigDecimal balance,
        LocalDateTime createdAt) {
}
