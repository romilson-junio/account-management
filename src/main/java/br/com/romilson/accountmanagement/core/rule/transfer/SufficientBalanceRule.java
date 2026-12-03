package br.com.romilson.accountmanagement.core.rule.transfer;

import br.com.romilson.accountmanagement.core.exception.InsufficientBalanceException;
import br.com.romilson.accountmanagement.core.model.context.TransferContext;
import br.com.romilson.accountmanagement.core.rule.Rule;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class SufficientBalanceRule implements Rule<TransferContext> {

    @Override
    public void check(TransferContext context) {
        if (!context.source().hasEnoughBalance(context.amount())) {
            throw new InsufficientBalanceException("Insufficient balance in account " + context.source().getId());
        }
    }
}
