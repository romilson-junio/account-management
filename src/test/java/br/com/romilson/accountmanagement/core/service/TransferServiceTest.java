package br.com.romilson.accountmanagement.core.service;

import br.com.romilson.accountmanagement.core.event.TransferCompletedEvent;
import br.com.romilson.accountmanagement.core.exception.AccountNotFoundException;
import br.com.romilson.accountmanagement.core.exception.InsufficientBalanceException;
import br.com.romilson.accountmanagement.core.exception.InvalidAmountException;
import br.com.romilson.accountmanagement.core.exception.SameAccountTransferException;
import br.com.romilson.accountmanagement.core.lock.TransferAccountLocker;
import br.com.romilson.accountmanagement.core.model.Account;
import br.com.romilson.accountmanagement.core.model.Transaction;
import br.com.romilson.accountmanagement.core.port.repository.AccountRepositoryPort;
import br.com.romilson.accountmanagement.core.port.repository.TransactionRepositoryPort;
import br.com.romilson.accountmanagement.core.rule.RulePipeline;
import br.com.romilson.accountmanagement.core.rule.transfer.DifferentAccountsRule;
import br.com.romilson.accountmanagement.core.rule.transfer.PositiveAmountRule;
import br.com.romilson.accountmanagement.core.rule.transfer.SufficientBalanceRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Transfer service")
@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private AccountRepositoryPort accountRepository;

    @Mock
    private TransactionRepositoryPort transactionRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private TransferService transferService;

    @BeforeEach
    void setUp() {
        transferService = new TransferService(
                accountRepository,
                transactionRepository,
                new TransferAccountLocker(accountRepository),
                eventPublisher,
                new RulePipeline<>("transfer-before-lock", List.of(new PositiveAmountRule(), new DifferentAccountsRule())),
                new RulePipeline<>("transfer-after-lock", List.of(new SufficientBalanceRule())));
    }

    @Nested
    @DisplayName("Completed transfer")
    class Completed {

        @Test
        @DisplayName("debits the source, credits the target and records the transaction")
        void shouldTransferWhenBalanceIsEnough() {
            Account source = account(1L, "500.00");
            Account target = account(2L, "100.00");
            when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(source));
            when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(target));
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
                Transaction transaction = invocation.getArgument(0);
                transaction.setId(10L);
                return transaction;
            });

            Transaction result = transferService.transfer(1L, 2L, new BigDecimal("150.00"));

            assertThat(result.getId()).isEqualTo(10L);
            assertThat(result.getSourceAccountId()).isEqualTo(1L);
            assertThat(result.getTargetAccountId()).isEqualTo(2L);
            assertThat(result.getAmount()).isEqualByComparingTo("150.00");
            assertThat(source.getBalance()).isEqualByComparingTo("350.00");
            assertThat(target.getBalance()).isEqualByComparingTo("250.00");
            verify(accountRepository).save(source);
            verify(accountRepository).save(target);
        }

        @Test
        @DisplayName("publishes the transfer completed event")
        void shouldPublishEventAfterTransfer() {
            when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account(1L, "500.00")));
            when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(account(2L, "0.00")));
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
                Transaction transaction = invocation.getArgument(0);
                transaction.setId(7L);
                return transaction;
            });

            transferService.transfer(1L, 2L, new BigDecimal("50.00"));

            ArgumentCaptor<TransferCompletedEvent> captor = ArgumentCaptor.forClass(TransferCompletedEvent.class);
            verify(eventPublisher).publishEvent(captor.capture());
            TransferCompletedEvent event = captor.getValue();
            assertThat(event.transactionId()).isEqualTo(7L);
            assertThat(event.sourceAccountId()).isEqualTo(1L);
            assertThat(event.targetAccountId()).isEqualTo(2L);
            assertThat(event.amount()).isEqualByComparingTo("50.00");
        }
    }

    @Nested
    @DisplayName("Rejected before locking the accounts")
    class RejectedBeforeLock {

        @Test
        @DisplayName("does not transfer to the same account")
        void shouldNotTransferToTheSameAccount() {
            assertThatThrownBy(() -> transferService.transfer(1L, 1L, new BigDecimal("10.00")))
                    .isInstanceOf(SameAccountTransferException.class);

            verifyNoInteractions(accountRepository, transactionRepository, eventPublisher);
        }

        @Test
        @DisplayName("does not transfer a zero amount")
        void shouldNotTransferZeroAmount() {
            assertThatThrownBy(() -> transferService.transfer(1L, 2L, BigDecimal.ZERO))
                    .isInstanceOf(InvalidAmountException.class);

            verifyNoInteractions(accountRepository, transactionRepository, eventPublisher);
        }

        @Test
        @DisplayName("does not transfer a null amount")
        void shouldNotTransferNullAmount() {
            assertThatThrownBy(() -> transferService.transfer(1L, 2L, null))
                    .isInstanceOf(InvalidAmountException.class);

            verifyNoInteractions(accountRepository, transactionRepository, eventPublisher);
        }
    }

    @Nested
    @DisplayName("Rejected after locking the accounts")
    class RejectedByAccounts {

        @Test
        @DisplayName("does not transfer when the balance is insufficient")
        void shouldNotTransferWhenBalanceIsInsufficient() {
            Account source = account(1L, "100.00");
            Account target = account(2L, "0.00");
            when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(source));
            when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(target));

            assertThatThrownBy(() -> transferService.transfer(1L, 2L, new BigDecimal("100.01")))
                    .isInstanceOf(InsufficientBalanceException.class)
                    .hasMessage("Insufficient balance in account 1");

            assertThat(source.getBalance()).isEqualByComparingTo("100.00");
            assertThat(target.getBalance()).isEqualByComparingTo("0.00");
            verify(accountRepository, never()).save(any());
            verifyNoInteractions(transactionRepository, eventPublisher);
        }

        @Test
        @DisplayName("fails when the target account does not exist")
        void shouldFailWhenTargetAccountDoesNotExist() {
            when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account(1L, "100.00")));
            when(accountRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> transferService.transfer(1L, 99L, new BigDecimal("10.00")))
                    .isInstanceOf(AccountNotFoundException.class)
                    .hasMessage("Account not found: 99");

            verify(accountRepository, never()).save(any());
            verifyNoInteractions(transactionRepository, eventPublisher);
        }
    }

    private Account account(Long id, String balance) {
        return Account.builder()
                .id(id)
                .name("Account " + id)
                .document("0000000000" + id)
                .balance(new BigDecimal(balance))
                .build();
    }
}
