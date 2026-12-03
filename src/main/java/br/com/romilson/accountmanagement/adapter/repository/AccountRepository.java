package br.com.romilson.accountmanagement.adapter.repository;

import br.com.romilson.accountmanagement.adapter.repository.jpa.AccountJpaRepository;
import br.com.romilson.accountmanagement.adapter.repository.mapper.AccountEntityMapper;
import br.com.romilson.accountmanagement.core.model.Account;
import br.com.romilson.accountmanagement.core.port.repository.AccountRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AccountRepository implements AccountRepositoryPort {

    private final AccountJpaRepository jpaRepository;
    private final AccountEntityMapper mapper;

    @Override
    public Account save(Account account) {
        return mapper.toModel(jpaRepository.save(mapper.toEntity(account)));
    }

    @Override
    public Optional<Account> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toModel);
    }

    @Override
    public Optional<Account> findByIdForUpdate(Long id) {
        return jpaRepository.findByIdForUpdate(id).map(mapper::toModel);
    }

    @Override
    public Page<Account> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(mapper::toModel);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public boolean existsByDocument(String document) {
        return jpaRepository.existsByDocument(document);
    }
}
