package com.auth.api.framework.shared.email.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Só é lida com EMAIL_PROVIDER=smtp (MAIL_HOST, MAIL_PORT, MAIL_USERNAME, MAIL_PASSWORD). */
@Validated
@ConfigurationProperties(prefix = "app.email.smtp")
public record SmtpEmailProperties(
        @NotBlank String host,
        @NotNull Integer port,
        String username,
        String password
) {
}
