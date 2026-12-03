package br.com.romilson.accountmanagement.core.rule.account.create;

import br.com.romilson.accountmanagement.core.exception.InvalidAmountException;
import br.com.romilson.accountmanagement.core.model.command.account.CreateAccountCommand;
import br.com.romilson.accountmanagement.core.rule.Rule;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class NonNegativeInitialBalanceRule implements Rule<CreateAccountCommand> {

    @Override
    public void check(CreateAccountCommand command) {
        if (command.initialBalance() != null && command.initialBalance().signum() < 0) {
            throw new InvalidAmountException("Initial balance cannot be negative");
        }
    }
}
