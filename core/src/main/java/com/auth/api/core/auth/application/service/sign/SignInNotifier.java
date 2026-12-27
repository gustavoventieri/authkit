package com.auth.api.core.auth.application.service.sign;

import com.auth.api.core.shared.email.EmailMessage;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailTemplateUseCase;
import com.auth.api.core.user.domain.UserDomain;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Envia o e-mail de "novo acesso". Disparado apenas quando o login é concluído
 * (após o segundo fator), não mais após a senha.
 */
public class SignInNotifier {

    // Ex.: "Jan 5, 2026 at 14:30 UTC" — UTC explícito para não depender do fuso do servidor
    private static final DateTimeFormatter LOGIN_DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy 'at' HH:mm 'UTC'", Locale.ENGLISH);

    private final EmailPort emailPort;
    private final EmailTemplateUseCase emailTemplateUseCase;

    public SignInNotifier(EmailPort emailPort, EmailTemplateUseCase emailTemplateUseCase) {
        this.emailPort = emailPort;
        this.emailTemplateUseCase = emailTemplateUseCase;
    }

    public void notifyNewSignIn(UserDomain user, String ip, String device) {
        emailPort.send(
                new EmailMessage(
                        user.email(),
                        "New sign-in to your account",
                        emailTemplateUseCase.buildNewLoginEmail(
                                user.name(),
                                device,
                                ip,
                                ZonedDateTime.now(ZoneOffset.UTC).format(LOGIN_DATE_FORMAT)
                        )
                )
        );
    }
}
