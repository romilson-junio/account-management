package br.com.romilson.accountmanagement.core.port.repository;

import br.com.romilson.accountmanagement.core.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionRepositoryPort {

    Transaction save(Transaction transaction);

    Page<Transaction> findByAccountId(Long accountId, Pageable pageable);
}
