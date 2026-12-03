package br.com.romilson.accountmanagement.core.service;

import br.com.romilson.accountmanagement.core.event.TransferCompletedEvent;
import br.com.romilson.accountmanagement.core.lock.TransferAccountLocker;
import br.com.romilson.accountmanagement.core.model.Transaction;
import br.com.romilson.accountmanagement.core.model.command.transfer.TransferCommand;
import br.com.romilson.accountmanagement.core.model.context.TransferContext;
import br.com.romilson.accountmanagement.core.port.repository.AccountRepositoryPort;
import br.com.romilson.accountmanagement.core.port.repository.TransactionRepositoryPort;
import br.com.romilson.accountmanagement.core.rule.RulePipeline;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferService {

    private final AccountRepositoryPort accountRepository;
    private final TransactionRepositoryPort transactionRepository;
    private final TransferAccountLocker accountLocker;
    private final ApplicationEventPublisher eventPublisher;
    private final RulePipeline<TransferCommand> beforeLockRules;
    private final RulePipeline<TransferContext> afterLockRules;

    @Transactional
    public Transaction transfer(Long sourceAccountId, Long targetAccountId, BigDecimal amount) {
        TransferCommand command = new TransferCommand(sourceAccountId, targetAccountId, amount);
        beforeLockRules.run(command);

        TransferContext context = accountLocker.lock(command);
        afterLockRules.run(context);

        context.source().debit(amount);
        context.target().credit(amount);
        accountRepository.save(context.source());
        accountRepository.save(context.target());

        Transaction transaction = transactionRepository.save(Transaction.builder()
                .sourceAccountId(sourceAccountId)
                .targetAccountId(targetAccountId)
                .amount(amount)
                .createdAt(LocalDateTime.now())
                .build());

        eventPublisher.publishEvent(TransferCompletedEvent.from(transaction));

        log.info("Transfer {} completed from account {} to account {}", transaction.getId(), sourceAccountId, targetAccountId);
        return transaction;
    }
}
