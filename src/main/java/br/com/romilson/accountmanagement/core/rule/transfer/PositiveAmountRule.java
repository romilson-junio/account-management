package br.com.romilson.accountmanagement.core.rule.transfer;

import br.com.romilson.accountmanagement.core.exception.InvalidAmountException;
import br.com.romilson.accountmanagement.core.model.command.transfer.TransferCommand;
import br.com.romilson.accountmanagement.core.rule.Rule;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class PositiveAmountRule implements Rule<TransferCommand> {

    @Override
    public void check(TransferCommand command) {
        if (command.amount() == null || command.amount().signum() <= 0) {
            throw new InvalidAmountException("Transfer amount must be greater than zero");
        }
    }
}
