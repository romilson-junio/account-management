package br.com.romilson.accountmanagement.integration;

import br.com.romilson.accountmanagement.core.exception.InsufficientBalanceException;
import br.com.romilson.accountmanagement.core.model.Account;
import br.com.romilson.accountmanagement.core.model.command.account.CreateAccountCommand;
import br.com.romilson.accountmanagement.core.port.notification.NotificationPort;
import br.com.romilson.accountmanagement.core.service.AccountService;
import br.com.romilson.accountmanagement.core.service.StatementService;
import br.com.romilson.accountmanagement.core.service.TransferService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Concurrent transfers")
@SpringBootTest
@ActiveProfiles("test")
class ConcurrentTransferIntegrationTest {

    private static final int THREADS = 20;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransferService transferService;

    @Autowired
    private StatementService statementService;

    @MockitoBean
    private NotificationPort notificationPort;

    @Test
    @DisplayName("keeps the balance consistent with concurrent transfers from the same account")
    void shouldKeepBalanceConsistentWithConcurrentTransfersFromSameAccount() throws Exception {
        Account source = createAccount("11111111111", "1000.00");
        Account target = createAccount("22222222222", "0.00");
        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        runConcurrently(() -> {
            try {
                transferService.transfer(source.getId(), target.getId(), new BigDecimal("100.00"));
                succeeded.incrementAndGet();
            } catch (InsufficientBalanceException ex) {
                rejected.incrementAndGet();
            }
            return null;
        });

        assertThat(succeeded.get()).isEqualTo(10);
        assertThat(rejected.get()).isEqualTo(10);
        assertThat(accountService.findById(source.getId()).getBalance()).isEqualByComparingTo("0.00");
        assertThat(accountService.findById(target.getId()).getBalance()).isEqualByComparingTo("1000.00");
        assertThat(statementService.findByAccountId(source.getId(), PageRequest.of(0, 50)).getTotalElements())
                .isEqualTo(10);
    }

    @Test
    @DisplayName("does not deadlock with transfers in opposite directions")
    void shouldNotDeadlockWithTransfersInOppositeDirections() throws Exception {
        Account first = createAccount("33333333333", "500.00");
        Account second = createAccount("44444444444", "500.00");
        AtomicInteger counter = new AtomicInteger();

        runConcurrently(() -> {
            if (counter.getAndIncrement() % 2 == 0) {
                transferService.transfer(first.getId(), second.getId(), new BigDecimal("10.00"));
            } else {
                transferService.transfer(second.getId(), first.getId(), new BigDecimal("10.00"));
            }
            return null;
        });

        BigDecimal total = accountService.findById(first.getId()).getBalance()
                .add(accountService.findById(second.getId()).getBalance());
        assertThat(total).isEqualByComparingTo("1000.00");
        assertThat(accountService.findById(first.getId()).getBalance()).isEqualByComparingTo("500.00");
    }

    private Account createAccount(String document, String balance) {
        return accountService.create(new CreateAccountCommand("Account " + document, document, new BigDecimal(balance)));
    }

    private void runConcurrently(Callable<Void> task) throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        try {
            List<Callable<Void>> tasks = new ArrayList<>();
            for (int i = 0; i < THREADS; i++) {
                tasks.add(task);
            }
            for (Future<Void> future : executor.invokeAll(tasks)) {
                future.get();
            }
        } finally {
            executor.shutdown();
        }
    }
}
