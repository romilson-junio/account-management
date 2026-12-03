package br.com.romilson.accountmanagement.core.service;

import br.com.romilson.accountmanagement.core.event.TransferCompletedEvent;
import br.com.romilson.accountmanagement.core.model.Notification;
import br.com.romilson.accountmanagement.core.port.notification.NotificationPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationPort notificationPort;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTransferCompleted(TransferCompletedEvent event) {
        send(new Notification(event.sourceAccountId(),
                "You sent " + event.amount() + " to account " + event.targetAccountId()));
        send(new Notification(event.targetAccountId(),
                "You received " + event.amount() + " from account " + event.sourceAccountId()));
    }

    private void send(Notification notification) {
        try {
            notificationPort.send(notification);
            log.info("Notification sent to account {}", notification.accountId());
        } catch (Exception ex) {
            log.error("Failed to send notification to account {}: {}", notification.accountId(), ex.getMessage());
        }
    }
}
