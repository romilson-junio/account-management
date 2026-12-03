package br.com.romilson.accountmanagement.core.lock;

import br.com.romilson.accountmanagement.core.exception.AccountNotFoundException;
import br.com.romilson.accountmanagement.core.model.Account;
import br.com.romilson.accountmanagement.core.model.command.transfer.TransferCommand;
import br.com.romilson.accountmanagement.core.model.context.TransferContext;
import br.com.romilson.accountmanagement.core.port.repository.AccountRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

@DisplayName("Transfer account locker")
@ExtendWith(MockitoExtension.class)
class TransferAccountLockerTest {

    @Mock
    private AccountRepositoryPort accountRepository;

    @InjectMocks
    private TransferAccountLocker locker;

    @Test
    @DisplayName("locks the accounts in ascending id order")
    void shouldLockAccountsInAscendingIdOrder() {
        Account source = account(8L);
        Account target = account(3L);
        when(accountRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(target));
        when(accountRepository.findByIdForUpdate(8L)).thenReturn(Optional.of(source));
        TransferCommand command = new TransferCommand(8L, 3L, BigDecimal.ONE);

        TransferContext context = locker.lock(command);

        InOrder order = inOrder(accountRepository);
        order.verify(accountRepository).findByIdForUpdate(3L);
        order.verify(accountRepository).findByIdForUpdate(8L);
        assertThat(context.command()).isSameAs(command);
        assertThat(context.source()).isSameAs(source);
        assertThat(context.target()).isSameAs(target);
    }

    @Test
    @DisplayName("fails when an account does not exist")
    void shouldFailWhenAccountDoesNotExist() {
        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> locker.lock(new TransferCommand(1L, 2L, BigDecimal.ONE)))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessage("Account not found: 1");
    }

    private Account account(Long id) {
        return Account.builder().id(id).balance(BigDecimal.TEN).build();
    }
}
