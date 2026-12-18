package org.dpp.backend.vies;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

@Component
public class ViesClient {
    private final RestClient restClient;


    public ViesClient(RestClient.Builder restClientBuilder,
                      @Value("${app.vies.base-url}") String baseUrl) {

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public VatCheckStatus check(String vatId) {
        // "DE123456789" → Ländercode "DE", Nummer "123456789"
        String countryCode = vatId.substring(0, 2);
        String number = vatId.substring(2);

        try {
            ViesResponseDto response = restClient.get()
                    .uri("/ms/{countryCode}/vat/{number}", countryCode, number)
                    .retrieve()
                    .body(ViesResponseDto.class);

            if (response == null) {
                return VatCheckStatus.UNAVAILABLE;
            }
            if (response.isValid()) {
                return VatCheckStatus.VALID;
            }
            if ("INVALID".equals(response.userError())) {
                return VatCheckStatus.INVALID;
            }
            return VatCheckStatus.UNAVAILABLE;

        } catch (RestClientException e) {
            return VatCheckStatus.UNAVAILABLE;
        }
    }
}


