package br.com.romilson.accountmanagement.adapter.notification;

import br.com.romilson.accountmanagement.config.ResilienceConfig;
import br.com.romilson.accountmanagement.config.RestClientConfig;
import br.com.romilson.accountmanagement.core.model.Notification;
import br.com.romilson.accountmanagement.core.port.notification.NotificationPort;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Notification client")
@SpringJUnitConfig({NotificationClient.class, RestClientConfig.class, ResilienceConfig.class})
class NotificationClientTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("notification.url", wireMock::baseUrl);
    }

    @Autowired
    private NotificationPort notificationClient;

    private final Notification notification = new Notification(1L, "You sent 10.00 to account 2");

    @Test
    @DisplayName("sends the notification to the external service")
    void shouldSendNotification() {
        wireMock.stubFor(post("/notifications").willReturn(aResponse().withStatus(200)));

        notificationClient.send(notification);

        wireMock.verify(1, postRequestedFor(urlEqualTo("/notifications"))
                .withRequestBody(equalToJson("""
                        {"accountId": 1, "message": "You sent 10.00 to account 2"}
                        """)));
    }

    @Test
    @DisplayName("retries and succeeds when the service recovers")
    void shouldRetryAndSucceedWhenServiceRecovers() {
        wireMock.stubFor(post("/notifications").inScenario("recovery")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("recovered"));
        wireMock.stubFor(post("/notifications").inScenario("recovery")
                .whenScenarioStateIs("recovered")
                .willReturn(aResponse().withStatus(200)));

        assertThatCode(() -> notificationClient.send(notification)).doesNotThrowAnyException();

        wireMock.verify(2, postRequestedFor(urlEqualTo("/notifications")));
    }

    @Test
    @DisplayName("retries three times and fails when the service stays down")
    void shouldRetryThreeTimesAndFailWhenServiceIsDown() {
        wireMock.stubFor(post("/notifications").willReturn(aResponse().withStatus(500)));

        assertThatThrownBy(() -> notificationClient.send(notification))
                .isInstanceOf(HttpServerErrorException.class);

        wireMock.verify(4, postRequestedFor(urlEqualTo("/notifications")));
    }

    @Test
    @DisplayName("does not retry on a 4xx client error")
    void shouldNotRetryOnClientError() {
        wireMock.stubFor(post("/notifications").willReturn(aResponse().withStatus(400)));

        assertThatThrownBy(() -> notificationClient.send(notification))
                .isInstanceOf(HttpClientErrorException.class);

        wireMock.verify(1, postRequestedFor(urlEqualTo("/notifications")));
    }
}
