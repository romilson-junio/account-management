package br.com.romilson.accountmanagement.core.rule.transfer;

import br.com.romilson.accountmanagement.core.exception.InvalidAmountException;
import br.com.romilson.accountmanagement.core.model.command.transfer.TransferCommand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Positive amount rule")
class PositiveAmountRuleTest {

    private final PositiveAmountRule rule = new PositiveAmountRule();

    @Test
    @DisplayName("accepts a positive amount")
    void shouldAcceptPositiveAmount() {
        assertThatCode(() -> rule.check(command(new BigDecimal("0.01")))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("rejects zero")
    void shouldRejectZero() {
        assertThatThrownBy(() -> rule.check(command(BigDecimal.ZERO))).isInstanceOf(InvalidAmountException.class);
    }

    @Test
    @DisplayName("rejects a negative amount")
    void shouldRejectNegative() {
        assertThatThrownBy(() -> rule.check(command(new BigDecimal("-1.00")))).isInstanceOf(InvalidAmountException.class);
    }

    @Test
    @DisplayName("rejects a null amount")
    void shouldRejectNull() {
        assertThatThrownBy(() -> rule.check(command(null))).isInstanceOf(InvalidAmountException.class);
    }

    private TransferCommand command(BigDecimal amount) {
        return new TransferCommand(1L, 2L, amount);
    }
}
