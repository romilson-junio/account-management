package br.com.romilson.accountmanagement.core.model.context;

import br.com.romilson.accountmanagement.core.model.Account;
import br.com.romilson.accountmanagement.core.model.command.transfer.TransferCommand;

import java.math.BigDecimal;

public record TransferContext(TransferCommand command, Account source, Account target) {

    public BigDecimal amount() {
        return command.amount();
    }
}
