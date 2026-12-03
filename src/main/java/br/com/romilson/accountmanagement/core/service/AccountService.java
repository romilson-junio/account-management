package br.com.romilson.accountmanagement.core.service;

import br.com.romilson.accountmanagement.core.exception.AccountNotFoundException;
import br.com.romilson.accountmanagement.core.model.Account;
import br.com.romilson.accountmanagement.core.model.command.account.CreateAccountCommand;
import br.com.romilson.accountmanagement.core.port.repository.AccountRepositoryPort;
import br.com.romilson.accountmanagement.core.rule.RulePipeline;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepositoryPort accountRepository;
    private final RulePipeline<CreateAccountCommand> createAccountRules;

    @Transactional
    public Account create(CreateAccountCommand command) {
        createAccountRules.run(command);
        Account account = Account.open(
                command.name(),
                command.document(),
                command.initialBalance(),
                LocalDateTime.now());
        return accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public Account findById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() ->
                        new AccountNotFoundException("Account not found: " + id));
    }

    @Transactional(readOnly = true)
    public Page<Account> findAll(Pageable pageable) {
        return accountRepository.findAll(pageable);
    }
}
