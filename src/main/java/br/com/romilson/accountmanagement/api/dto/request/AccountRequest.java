package br.com.romilson.accountmanagement.api.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AccountRequest(
        @NotBlank(message = "name is required")
        @Size(max = 150, message = "name must have at most 150 characters")
        String name,

        @NotBlank(message = "document is required")
        @Pattern(regexp = "\\d{11}|\\d{14}", message = "document must have 11 (CPF) or 14 (CNPJ) digits")
        String document,

        @NotNull(message = "initialBalance is required")
        @PositiveOrZero(message = "initialBalance cannot be negative")
        @Digits(integer = 17, fraction = 2, message = "initialBalance must have at most 2 decimal places")
        BigDecimal initialBalance) {
}
