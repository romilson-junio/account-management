package br.com.romilson.accountmanagement.api.controller;

import br.com.romilson.accountmanagement.api.mapper.AccountMapperImpl;
import br.com.romilson.accountmanagement.api.mapper.TransactionMapperImpl;
import br.com.romilson.accountmanagement.core.exception.AccountNotFoundException;
import br.com.romilson.accountmanagement.core.exception.DocumentAlreadyExistsException;
import br.com.romilson.accountmanagement.core.model.Account;
import br.com.romilson.accountmanagement.core.model.Transaction;
import br.com.romilson.accountmanagement.core.model.command.account.CreateAccountCommand;
import br.com.romilson.accountmanagement.core.service.AccountService;
import br.com.romilson.accountmanagement.core.service.StatementService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Accounts API")
@WebMvcTest(AccountController.class)
@Import({AccountMapperImpl.class, TransactionMapperImpl.class})
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private StatementService statementService;

    @Nested
    @DisplayName("POST /accounts")
    class CreateAccount {

        @Test
        @DisplayName("returns 201 with the created account")
        void shouldCreateAccount() throws Exception {
            when(accountService.create(any(CreateAccountCommand.class))).thenReturn(account(1L));

            mockMvc.perform(post("/accounts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"name": "Maria Silva", "document": "12345678901", "initialBalance": 100.00}
                                    """))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", "http://localhost/accounts/1"))
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.name").value("Maria Silva"))
                    .andExpect(jsonPath("$.balance").value(100.00));
        }

        @Test
        @DisplayName("returns 400 when the account is invalid")
        void shouldReturnBadRequestWhenAccountIsInvalid() throws Exception {
            mockMvc.perform(post("/accounts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"name": "", "document": "123", "initialBalance": -1}
                                    """))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.fields.length()").value(3));

            verifyNoInteractions(accountService);
        }

        @Test
        @DisplayName("returns 422 when the document already exists")
        void shouldReturnUnprocessableContentWhenDocumentAlreadyExists() throws Exception {
            when(accountService.create(any(CreateAccountCommand.class)))
                    .thenThrow(new DocumentAlreadyExistsException("An account with document 12345678901 already exists"));

            mockMvc.perform(post("/accounts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"name": "Maria Silva", "document": "12345678901", "initialBalance": 100.00}
                                    """))
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.message").value("An account with document 12345678901 already exists"));
        }
    }

    @Nested
    @DisplayName("GET /accounts/{id}")
    class FindAccount {

        @Test
        @DisplayName("returns the account and its balance")
        void shouldFindAccountById() throws Exception {
            when(accountService.findById(1L)).thenReturn(account(1L));

            mockMvc.perform(get("/accounts/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.document").value("12345678901"));
        }

        @Test
        @DisplayName("returns 404 when the account does not exist")
        void shouldReturnNotFoundWhenAccountDoesNotExist() throws Exception {
            when(accountService.findById(99L)).thenThrow(new AccountNotFoundException("Account not found: 99"));

            mockMvc.perform(get("/accounts/99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Account not found: 99"));
        }
    }

    @Nested
    @DisplayName("GET /accounts")
    class ListAccounts {

        @Test
        @DisplayName("returns the paginated list of accounts")
        void shouldListAccounts() throws Exception {
            when(accountService.findAll(any())).thenReturn(new PageImpl<>(List.of(account(1L)), PageRequest.of(0, 20), 1));

            mockMvc.perform(get("/accounts"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.totalElements").value(1));
        }

        @Test
        @DisplayName("returns 400 when the sort field does not exist")
        void shouldReturnBadRequestWhenSortIsInvalid() throws Exception {
            when(accountService.findAll(any()))
                    .thenThrow(new InvalidDataAccessApiUsageException("Sort expression must only contain property references"));

            mockMvc.perform(get("/accounts").param("sort", "[\"name\"]"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Invalid sort parameter"));
        }
    }

    @Nested
    @DisplayName("GET /accounts/{id}/transactions")
    class Statement {

        @Test
        @DisplayName("returns each transaction as DEBIT or CREDIT relative to the account")
        void shouldReturnStatementWithDebitAndCredit() throws Exception {
            Transaction sent = Transaction.builder().id(1L).sourceAccountId(1L).targetAccountId(2L)
                    .amount(new BigDecimal("30.00")).createdAt(LocalDateTime.now()).build();
            Transaction received = Transaction.builder().id(2L).sourceAccountId(3L).targetAccountId(1L)
                    .amount(new BigDecimal("10.00")).createdAt(LocalDateTime.now()).build();
            when(statementService.findByAccountId(eq(1L), any()))
                    .thenReturn(new PageImpl<>(List.of(sent, received), PageRequest.of(0, 20), 2));

            mockMvc.perform(get("/accounts/1/transactions"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].type").value("DEBIT"))
                    .andExpect(jsonPath("$.content[0].accountTransactedWith").value(2))
                    .andExpect(jsonPath("$.content[1].type").value("CREDIT"))
                    .andExpect(jsonPath("$.content[1].accountTransactedWith").value(3));
        }
    }

    private Account account(Long id) {
        return Account.builder()
                .id(id)
                .name("Maria Silva")
                .document("12345678901")
                .balance(new BigDecimal("100.00"))
                .createdAt(LocalDateTime.now())
                .build();
    }
}
