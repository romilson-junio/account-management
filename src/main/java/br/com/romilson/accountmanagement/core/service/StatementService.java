package br.com.romilson.accountmanagement.core.service;

import br.com.romilson.accountmanagement.core.exception.AccountNotFoundException;
import br.com.romilson.accountmanagement.core.model.Transaction;
import br.com.romilson.accountmanagement.core.port.repository.AccountRepositoryPort;
import br.com.romilson.accountmanagement.core.port.repository.TransactionRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StatementService {

    private final AccountRepositoryPort accountRepository;
    private final TransactionRepositoryPort transactionRepository;

    @Transactional(readOnly = true)
    public Page<Transaction> findByAccountId(Long accountId, Pageable pageable) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountNotFoundException("Account not found: " + accountId);
        }
        return transactionRepository.findByAccountId(accountId, pageable);
    }
}
