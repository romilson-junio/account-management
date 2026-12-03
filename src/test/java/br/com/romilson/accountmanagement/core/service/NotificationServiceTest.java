package br.com.romilson.accountmanagement.core.service;

import br.com.romilson.accountmanagement.core.event.TransferCompletedEvent;
import br.com.romilson.accountmanagement.core.model.Notification;
import br.com.romilson.accountmanagement.core.port.notification.NotificationPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@DisplayName("Notification service")
@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationPort notificationPort;

    @InjectMocks
    private NotificationService notificationService;

    private final TransferCompletedEvent event = new TransferCompletedEvent(
            1L, 10L, 20L, new BigDecimal("50.00"), LocalDateTime.now());

    @Test
    @DisplayName("notifies the source and the target accounts")
    void shouldNotifySourceAndTargetAccounts() {
        notificationService.onTransferCompleted(event);

        verify(notificationPort).send(new Notification(10L, "You sent 50.00 to account 20"));
        verify(notificationPort).send(new Notification(20L, "You received 50.00 from account 10"));
    }

    @Test
    @DisplayName("still notifies the target when the source notification fails")
    void shouldNotifyTargetEvenWhenSourceNotificationFails() {
        doThrow(new ResourceAccessException("timeout"))
                .when(notificationPort).send(new Notification(10L, "You sent 50.00 to account 20"));

        notificationService.onTransferCompleted(event);

        verify(notificationPort).send(new Notification(20L, "You received 50.00 from account 10"));
    }
}
