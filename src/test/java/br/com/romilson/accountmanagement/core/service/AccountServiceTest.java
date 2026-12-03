package br.com.romilson.accountmanagement.core.service;

import br.com.romilson.accountmanagement.core.exception.AccountNotFoundException;
import br.com.romilson.accountmanagement.core.exception.DocumentAlreadyExistsException;
import br.com.romilson.accountmanagement.core.exception.InvalidAmountException;
import br.com.romilson.accountmanagement.core.model.Account;
import br.com.romilson.accountmanagement.core.model.command.account.CreateAccountCommand;
import br.com.romilson.accountmanagement.core.port.repository.AccountRepositoryPort;
import br.com.romilson.accountmanagement.core.rule.RulePipeline;
import br.com.romilson.accountmanagement.core.rule.account.create.NonNegativeInitialBalanceRule;
import br.com.romilson.accountmanagement.core.rule.account.create.UniqueDocumentRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Account service")
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepositoryPort accountRepository;

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService(
                accountRepository,
                new RulePipeline<>("create-account", List.of(new UniqueDocumentRule(accountRepository), new NonNegativeInitialBalanceRule())));
    }

    @Nested
    @DisplayName("Create account")
    class Create {

        @Test
        @DisplayName("creates the account with the balance scaled to two decimals")
        void shouldCreateAccount() {
            CreateAccountCommand command = newCommand(new BigDecimal("100.5"));
            when(accountRepository.existsByDocument("12345678901")).thenReturn(false);
            when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
                Account saved = invocation.getArgument(0);
                return Account.builder()
                        .id(1L)
                        .name(saved.getName())
                        .document(saved.getDocument())
                        .balance(saved.getBalance())
                        .createdAt(saved.getCreatedAt())
                        .build();
            });

            Account result = accountService.create(command);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getBalance()).isEqualTo(new BigDecimal("100.50"));
            assertThat(result.getCreatedAt()).isNotNull();
        }

        @Test
        @DisplayName("creates the account with zero balance when the initial balance is null")
        void shouldCreateAccountWithZeroBalanceWhenInitialBalanceIsNull() {
            when(accountRepository.existsByDocument("12345678901")).thenReturn(false);
            when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

            Account result = accountService.create(newCommand(null));

            assertThat(result.getBalance()).isEqualTo(new BigDecimal("0.00"));
        }

        @Test
        @DisplayName("does not create an account with a duplicated document")
        void shouldNotCreateAccountWithDuplicatedDocument() {
            when(accountRepository.existsByDocument("12345678901")).thenReturn(true);

            assertThatThrownBy(() -> accountService.create(newCommand(BigDecimal.TEN)))
                    .isInstanceOf(DocumentAlreadyExistsException.class);

            verify(accountRepository, never()).save(any());
        }

        @Test
        @DisplayName("does not create an account with a negative balance")
        void shouldNotCreateAccountWithNegativeBalance() {
            when(accountRepository.existsByDocument("12345678901")).thenReturn(false);

            assertThatThrownBy(() -> accountService.create(newCommand(new BigDecimal("-1.00"))))
                    .isInstanceOf(InvalidAmountException.class);

            verify(accountRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Find account by id")
    class FindById {

        @Test
        @DisplayName("finds the account by id")
        void shouldFindAccountById() {
            Account account = newAccount(BigDecimal.TEN);
            when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

            assertThat(accountService.findById(1L)).isSameAs(account);
        }

        @Test
        @DisplayName("fails when the account is not found")
        void shouldFailWhenAccountIsNotFound() {
            when(accountRepository.findById(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> accountService.findById(1L))
                    .isInstanceOf(AccountNotFoundException.class)
                    .hasMessage("Account not found: 1");
        }
    }

    @Nested
    @DisplayName("List accounts")
    class FindAll {

        @Test
        @DisplayName("lists the accounts with pagination")
        void shouldListAccounts() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Account> page = new PageImpl<>(List.of(newAccount(BigDecimal.TEN)), pageable, 1);
            when(accountRepository.findAll(pageable)).thenReturn(page);

            assertThat(accountService.findAll(pageable).getContent()).hasSize(1);
        }
    }

    private CreateAccountCommand newCommand(BigDecimal initialBalance) {
        return new CreateAccountCommand("Maria Silva", "12345678901", initialBalance);
    }

    private Account newAccount(BigDecimal balance) {
        return Account.builder()
                .name("Maria Silva")
                .document("12345678901")
                .balance(balance)
                .build();
    }
}
