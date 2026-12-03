package br.com.romilson.accountmanagement.core.rule.account.create;

import br.com.romilson.accountmanagement.core.exception.InvalidAmountException;
import br.com.romilson.accountmanagement.core.model.command.account.CreateAccountCommand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Non-negative initial balance rule")
class NonNegativeInitialBalanceRuleTest {

    private final NonNegativeInitialBalanceRule rule = new NonNegativeInitialBalanceRule();

    @Test
    @DisplayName("accepts a null balance")
    void shouldAcceptNullBalance() {
        assertThatCode(() -> rule.check(command(null))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("accepts a zero balance")
    void shouldAcceptZeroBalance() {
        assertThatCode(() -> rule.check(command(BigDecimal.ZERO))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("rejects a negative balance")
    void shouldRejectNegativeBalance() {
        assertThatThrownBy(() -> rule.check(command(new BigDecimal("-0.01")))).isInstanceOf(InvalidAmountException.class);
    }

    private CreateAccountCommand command(BigDecimal balance) {
        return new CreateAccountCommand("Maria Silva", "12345678901", balance);
    }
}
