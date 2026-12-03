package br.com.romilson.accountmanagement.core.rule.transfer;

import br.com.romilson.accountmanagement.core.exception.SameAccountTransferException;
import br.com.romilson.accountmanagement.core.model.command.transfer.TransferCommand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Different accounts rule")
class DifferentAccountsRuleTest {

    private final DifferentAccountsRule rule = new DifferentAccountsRule();

    @Test
    @DisplayName("accepts different source and target accounts")
    void shouldAcceptDifferentAccounts() {
        assertThatCode(() -> rule.check(new TransferCommand(1L, 2L, BigDecimal.TEN))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("rejects the same account as source and target")
    void shouldRejectSameAccount() {
        assertThatThrownBy(() -> rule.check(new TransferCommand(1L, 1L, BigDecimal.TEN)))
                .isInstanceOf(SameAccountTransferException.class);
    }
}
