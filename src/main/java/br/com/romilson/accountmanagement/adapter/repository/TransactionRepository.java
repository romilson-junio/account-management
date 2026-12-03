package br.com.romilson.accountmanagement.adapter.repository;

import br.com.romilson.accountmanagement.adapter.repository.jpa.TransactionJpaRepository;
import br.com.romilson.accountmanagement.adapter.repository.mapper.TransactionEntityMapper;
import br.com.romilson.accountmanagement.core.model.Transaction;
import br.com.romilson.accountmanagement.core.port.repository.TransactionRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class TransactionRepository implements TransactionRepositoryPort {

    private final TransactionJpaRepository jpaRepository;
    private final TransactionEntityMapper mapper;

    @Override
    public Transaction save(Transaction transaction) {
        return mapper.toModel(jpaRepository.save(mapper.toEntity(transaction)));
    }

    @Override
    public Page<Transaction> findByAccountId(Long accountId, Pageable pageable) {
        return jpaRepository.findBySourceAccountIdOrTargetAccountId(accountId, accountId, pageable)
                .map(mapper::toModel);
    }
}
