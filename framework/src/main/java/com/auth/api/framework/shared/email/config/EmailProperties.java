package com.auth.api.framework.shared.email.config;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** @param provider por onde os e-mails saem: smtp ou resend (EMAIL_PROVIDER) */
@Validated
@ConfigurationProperties(prefix = "app.email")
public record EmailProperties(@NotNull EmailProvider provider) {
}
