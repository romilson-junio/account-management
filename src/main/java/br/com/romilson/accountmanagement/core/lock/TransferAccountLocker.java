package br.com.romilson.accountmanagement.core.lock;

import br.com.romilson.accountmanagement.core.exception.AccountNotFoundException;
import br.com.romilson.accountmanagement.core.model.Account;
import br.com.romilson.accountmanagement.core.model.command.transfer.TransferCommand;
import br.com.romilson.accountmanagement.core.model.context.TransferContext;
import br.com.romilson.accountmanagement.core.port.repository.AccountRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class TransferAccountLocker {

    private final AccountRepositoryPort accountRepository;

    public TransferContext lock(TransferCommand command) {
        Map<Long, Account> locked = new HashMap<>();

        Stream.of(command.sourceAccountId(), command.targetAccountId())
                .sorted()
                .forEach(id -> locked.put(id, lock(id)));
        return new TransferContext(command, locked.get(command.sourceAccountId()), locked.get(command.targetAccountId()));
    }

    private Account lock(Long id) {
        return accountRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new AccountNotFoundException("Account not found: " + id));
    }
}
