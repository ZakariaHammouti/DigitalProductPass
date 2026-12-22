package org.dpp.backend.mail;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;

@Service
public class MailClient {
    private final RestClient restClient;
    private final String apiToken;
    private final String inboxId;
    private final String from;

    public MailClient(RestClient.Builder restClientBuilder,
                      @Value("${app.mail.base-url}") String baseUrl,
                      @Value("${app.mail.api-token}") String apiToken,
                      @Value("${app.mail.inbox-id}") String inboxId,
                      @Value("${app.mail.from}") String from) {

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        this.apiToken = apiToken;
        this.inboxId = inboxId;
        this.from = from;

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .defaultHeader("Authorization", "Bearer " + apiToken)
                .build();
    }

    public void send(String to, String subject, String text, String html) {

        if (apiToken.isBlank()) {
            return;
        }

        MailRequest request = new MailRequest(
                new MailAddress(from),
                List.of(new MailAddress(to)),
                subject,
                text,
                html);

        restClient.post()
                .uri("/api/send/{inboxId}", inboxId)
                .body(request)
                .retrieve()
                .toBodilessEntity();

    }
}
