package br.com.romilson.accountmanagement.adapter.repository.jpa;

import br.com.romilson.accountmanagement.adapter.repository.entity.TransactionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, Long> {

    Page<TransactionEntity> findBySourceAccountIdOrTargetAccountId(Long sourceAccountId, Long targetAccountId, Pageable pageable);
}
