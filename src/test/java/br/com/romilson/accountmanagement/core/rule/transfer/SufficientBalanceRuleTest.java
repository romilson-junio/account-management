package br.com.romilson.accountmanagement.core.rule.transfer;

import br.com.romilson.accountmanagement.core.exception.InsufficientBalanceException;
import br.com.romilson.accountmanagement.core.model.Account;
import br.com.romilson.accountmanagement.core.model.command.transfer.TransferCommand;
import br.com.romilson.accountmanagement.core.model.context.TransferContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Sufficient balance rule")
class SufficientBalanceRuleTest {

    private final SufficientBalanceRule rule = new SufficientBalanceRule();

    @Test
    @DisplayName("accepts when the balance equals the amount")
    void shouldAcceptWhenBalanceEqualsAmount() {
        assertThatCode(() -> rule.check(context("100.00", "100.00"))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("rejects when the balance is lower than the amount")
    void shouldRejectWhenBalanceIsLowerThanAmount() {
        assertThatThrownBy(() -> rule.check(context("100.00", "100.01")))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessage("Insufficient balance in account 1");
    }

    private TransferContext context(String balance, String amount) {
        Account source = Account.builder().id(1L).balance(new BigDecimal(balance)).build();
        Account target = Account.builder().id(2L).balance(BigDecimal.ZERO).build();
        return new TransferContext(new TransferCommand(1L, 2L, new BigDecimal(amount)), source, target);
    }
}
