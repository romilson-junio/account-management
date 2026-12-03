package br.com.romilson.accountmanagement.core.port.repository;

import br.com.romilson.accountmanagement.core.model.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface AccountRepositoryPort {

    Account save(Account account);

    Optional<Account> findById(Long id);

    Optional<Account> findByIdForUpdate(Long id);

    Page<Account> findAll(Pageable pageable);

    boolean existsById(Long id);

    boolean existsByDocument(String document);
}
