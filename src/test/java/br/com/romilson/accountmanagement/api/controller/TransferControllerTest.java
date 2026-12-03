package br.com.romilson.accountmanagement.api.controller;

import br.com.romilson.accountmanagement.api.mapper.TransactionMapperImpl;
import br.com.romilson.accountmanagement.core.exception.AccountNotFoundException;
import br.com.romilson.accountmanagement.core.exception.InsufficientBalanceException;
import br.com.romilson.accountmanagement.core.model.Transaction;
import br.com.romilson.accountmanagement.core.service.TransferService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("POST /transfers")
@WebMvcTest(TransferController.class)
@Import(TransactionMapperImpl.class)
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransferService transferService;

    @Nested
    @DisplayName("Valid transfer")
    class Accepted {

        @Test
        @DisplayName("returns 201 with the transaction when the transfer is valid")
        void shouldTransfer() throws Exception {
            Transaction transaction = Transaction.builder()
                    .id(1L)
                    .sourceAccountId(1L)
                    .targetAccountId(2L)
                    .amount(new BigDecimal("25.50"))
                    .createdAt(LocalDateTime.now())
                    .build();
            when(transferService.transfer(1L, 2L, new BigDecimal("25.50"))).thenReturn(transaction);

            mockMvc.perform(post("/transfers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body(1, 2, "25.50")))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.amount").value(25.50));
        }
    }

    @Nested
    @DisplayName("Invalid transfer")
    class Rejected {

        @Test
        @DisplayName("returns 400 when the amount is not positive")
        void shouldReturnBadRequestWhenAmountIsNotPositive() throws Exception {
            mockMvc.perform(post("/transfers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body(1, 2, "0")))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fields[0].field").value("amount"));

            verifyNoInteractions(transferService);
        }

        @Test
        @DisplayName("returns 400 when the body is malformed")
        void shouldReturnBadRequestWhenBodyIsMalformed() throws Exception {
            mockMvc.perform(post("/transfers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"sourceAccountId\": \"abc\"}"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(transferService);
        }

        @Test
        @DisplayName("returns 422 when the balance is insufficient")
        void shouldReturnUnprocessableContentWhenBalanceIsInsufficient() throws Exception {
            when(transferService.transfer(1L, 2L, new BigDecimal("1000.00")))
                    .thenThrow(new InsufficientBalanceException("Insufficient balance in account 1"));

            mockMvc.perform(post("/transfers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body(1, 2, "1000.00")))
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.message").value("Insufficient balance in account 1"));
        }

        @Test
        @DisplayName("returns 404 when an account does not exist")
        void shouldReturnNotFoundWhenAccountDoesNotExist() throws Exception {
            when(transferService.transfer(1L, 99L, new BigDecimal("10.00")))
                    .thenThrow(new AccountNotFoundException("Account not found: 99"));

            mockMvc.perform(post("/transfers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body(1, 99, "10.00")))
                    .andExpect(status().isNotFound());
        }
    }

    private String body(long source, long target, String amount) {
        return """
                {"sourceAccountId": %d, "targetAccountId": %d, "amount": %s}
                """.formatted(source, target, amount);
    }
}
