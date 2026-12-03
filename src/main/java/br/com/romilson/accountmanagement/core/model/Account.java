package br.com.romilson.accountmanagement.core.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    private Long id;
    private String name;
    private String document;
    private BigDecimal balance;
    private LocalDateTime createdAt;

    public boolean hasEnoughBalance(BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }

    public void debit(BigDecimal amount) {
        balance = balance.subtract(amount);
    }

    public void credit(BigDecimal amount) {
        balance = balance.add(amount);
    }

    public static Account open(String name, String document, BigDecimal initialBalance, LocalDateTime openedAt) {
        BigDecimal balance = (initialBalance == null ? BigDecimal.ZERO : initialBalance).setScale(2, RoundingMode.HALF_EVEN);
        return Account.builder()
                .name(name)
                .document(document)
                .balance(balance)
                .createdAt(openedAt)
                .build();
    }
}
