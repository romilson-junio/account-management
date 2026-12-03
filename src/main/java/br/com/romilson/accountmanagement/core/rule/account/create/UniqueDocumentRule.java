package br.com.romilson.accountmanagement.core.rule.account.create;

import br.com.romilson.accountmanagement.core.exception.DocumentAlreadyExistsException;
import br.com.romilson.accountmanagement.core.model.command.account.CreateAccountCommand;
import br.com.romilson.accountmanagement.core.port.repository.AccountRepositoryPort;
import br.com.romilson.accountmanagement.core.rule.Rule;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@RequiredArgsConstructor
public class UniqueDocumentRule implements Rule<CreateAccountCommand> {

    private final AccountRepositoryPort accountRepository;

    @Override
    public void check(CreateAccountCommand command) {
        if (accountRepository.existsByDocument(command.document())) {
            throw new DocumentAlreadyExistsException("An account with document " + command.document() + " already exists");
        }
    }
}
