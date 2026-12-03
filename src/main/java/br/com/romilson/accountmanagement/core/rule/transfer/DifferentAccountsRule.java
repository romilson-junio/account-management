package br.com.romilson.accountmanagement.core.rule.transfer;

import br.com.romilson.accountmanagement.core.exception.SameAccountTransferException;
import br.com.romilson.accountmanagement.core.model.command.transfer.TransferCommand;
import br.com.romilson.accountmanagement.core.rule.Rule;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@Order(2)
public class DifferentAccountsRule implements Rule<TransferCommand> {

    @Override
    public void check(TransferCommand command) {
        if (Objects.equals(command.sourceAccountId(), command.targetAccountId())) {
            throw new SameAccountTransferException("Source and target accounts must be different");
        }
    }
}
