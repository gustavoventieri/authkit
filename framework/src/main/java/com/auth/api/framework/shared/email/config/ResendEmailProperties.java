package com.auth.api.framework.shared.email.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Só é lida com EMAIL_PROVIDER=resend.
 *
 * @param apiKey chave da API do Resend (RESEND_API_KEY)
 * @param from   remetente, de um domínio verificado no Resend (RESEND_FROM), ex.: Olimpo &lt;no-reply@example.com&gt;
 */
@Validated
@ConfigurationProperties(prefix = "app.email.resend")
public record ResendEmailProperties(
        @NotBlank String apiKey,
        @NotBlank String from
) {

    /** Não expõe a chave em logs nem em mensagens de erro. */
    @Override
    public String toString() {
        return "ResendEmailProperties[apiKey=***, from=" + from + "]";
    }
}
