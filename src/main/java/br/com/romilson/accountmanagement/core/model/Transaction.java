package br.com.romilson.accountmanagement.core.model;

import br.com.romilson.accountmanagement.core.model.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    private Long id;
    private Long sourceAccountId;
    private Long targetAccountId;
    private BigDecimal amount;
    private LocalDateTime createdAt;

    public TransactionType type(Long accountId) {
        return sourceAccountId.equals(accountId) ? TransactionType.DEBIT : TransactionType.CREDIT;
    }

    public Long accountTransactedWith(Long accountId) {
        return sourceAccountId.equals(accountId) ? targetAccountId : sourceAccountId;
    }
}
