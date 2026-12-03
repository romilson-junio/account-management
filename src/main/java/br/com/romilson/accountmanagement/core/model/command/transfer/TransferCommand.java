package br.com.romilson.accountmanagement.core.model.command.transfer;

import java.math.BigDecimal;

public record TransferCommand(Long sourceAccountId, Long targetAccountId, BigDecimal amount) {
}
