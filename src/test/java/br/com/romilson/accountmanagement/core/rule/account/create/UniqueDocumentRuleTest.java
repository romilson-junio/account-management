package br.com.romilson.accountmanagement.core.rule.account.create;

import br.com.romilson.accountmanagement.core.exception.DocumentAlreadyExistsException;
import br.com.romilson.accountmanagement.core.model.command.account.CreateAccountCommand;
import br.com.romilson.accountmanagement.core.port.repository.AccountRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@DisplayName("Unique document rule")
@ExtendWith(MockitoExtension.class)
class UniqueDocumentRuleTest {

    @Mock
    private AccountRepositoryPort accountRepository;

    @InjectMocks
    private UniqueDocumentRule rule;

    @Test
    @DisplayName("accepts a document that is not registered yet")
    void shouldAcceptNewDocument() {
        when(accountRepository.existsByDocument("12345678901")).thenReturn(false);

        assertThatCode(() -> rule.check(command())).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("rejects a document that is already registered")
    void shouldRejectExistingDocument() {
        when(accountRepository.existsByDocument("12345678901")).thenReturn(true);

        assertThatThrownBy(() -> rule.check(command())).isInstanceOf(DocumentAlreadyExistsException.class);
    }

    private CreateAccountCommand command() {
        return new CreateAccountCommand("Maria Silva", "12345678901", BigDecimal.TEN);
    }
}
