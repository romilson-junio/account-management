package br.com.romilson.accountmanagement.core.service;

import br.com.romilson.accountmanagement.core.exception.AccountNotFoundException;
import br.com.romilson.accountmanagement.core.model.Transaction;
import br.com.romilson.accountmanagement.core.port.repository.AccountRepositoryPort;
import br.com.romilson.accountmanagement.core.port.repository.TransactionRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Statement service")
@ExtendWith(MockitoExtension.class)
class StatementServiceTest {

    @Mock
    private AccountRepositoryPort accountRepository;

    @Mock
    private TransactionRepositoryPort transactionRepository;

    @InjectMocks
    private StatementService statementService;

    @Test
    @DisplayName("returns the transactions of the account")
    void shouldReturnTransactionsOfAccount() {
        Pageable pageable = PageRequest.of(0, 20);
        Transaction transaction = Transaction.builder()
                .id(1L)
                .sourceAccountId(1L)
                .targetAccountId(2L)
                .amount(BigDecimal.TEN)
                .build();
        Page<Transaction> page = new PageImpl<>(List.of(transaction), pageable, 1);
        when(accountRepository.existsById(1L)).thenReturn(true);
        when(transactionRepository.findByAccountId(1L, pageable)).thenReturn(page);

        assertThat(statementService.findByAccountId(1L, pageable).getContent()).containsExactly(transaction);
    }

    @Test
    @DisplayName("fails when the account does not exist")
    void shouldFailWhenAccountDoesNotExist() {
        when(accountRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> statementService.findByAccountId(1L, PageRequest.of(0, 20)))
                .isInstanceOf(AccountNotFoundException.class);

        verifyNoInteractions(transactionRepository);
    }
}
