package br.com.romilson.accountmanagement.core.model.command.account;

import java.math.BigDecimal;

public record CreateAccountCommand(String name, String document, BigDecimal initialBalance) {
}
