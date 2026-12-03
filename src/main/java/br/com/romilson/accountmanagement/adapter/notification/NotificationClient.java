package br.com.romilson.accountmanagement.adapter.notification;

import br.com.romilson.accountmanagement.core.model.Notification;
import br.com.romilson.accountmanagement.core.port.notification.NotificationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class NotificationClient implements NotificationPort {

    private final RestClient notificationRestClient;

    @Override
    @Retryable(
            includes = {HttpServerErrorException.class, ResourceAccessException.class},
            maxRetries = 3,
            delay = 500,
            multiplier = 2)
    public void send(Notification notification) {
        notificationRestClient.post()
                .uri("/notifications")
                .body(new NotificationRequest(notification.accountId(), notification.message()))
                .retrieve()
                .toBodilessEntity();
    }
}
