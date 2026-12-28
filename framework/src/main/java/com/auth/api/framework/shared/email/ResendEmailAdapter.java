package com.auth.api.framework.shared.email;

import com.auth.api.core.shared.email.EmailMessage;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailSendException;
import com.auth.api.framework.shared.email.config.ResendEmailProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;

/** Envio pela API HTTP do Resend (EMAIL_PROVIDER=resend): POST /emails. */
public class ResendEmailAdapter implements EmailPort {

    static final String API_URL = "https://api.resend.com";

    private final RestClient restClient;
    private final String from;

    /** O builder chega com o cliente HTTP (e os timeouts) já definido: nos testes, é o servidor simulado. */
    public ResendEmailAdapter(ResendEmailProperties properties, RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl(API_URL)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.apiKey())
                .build();
        this.from = properties.from();
    }

    @Override
    public void send(EmailMessage message) {
        ResendEmailRequest body = new ResendEmailRequest(from, List.of(message.recipient()), message.subject(), message.html());

        try {
            restClient.post()
                    .uri("/emails")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            // O corpo traz o motivo do Resend (ex.: domínio não verificado); a chave nunca aparece nele
            throw new EmailSendException(
                    "Failed to send email through Resend: HTTP " + exception.getStatusCode().value()
                            + " " + exception.getResponseBodyAsString(),
                    exception
            );
        } catch (RestClientException exception) {
            throw new EmailSendException("Failed to send email through Resend", exception);
        }
    }

    /** Formato do POST /emails do Resend. */
    record ResendEmailRequest(String from, List<String> to, String subject, String html) {
    }
}
