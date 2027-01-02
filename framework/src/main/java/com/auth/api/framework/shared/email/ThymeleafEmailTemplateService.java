package com.auth.api.framework.shared.email;

import com.auth.api.core.shared.email.EmailTemplateUseCase;
import com.auth.api.core.auth.domain.TokenPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.Duration;
import java.util.StringJoiner;


@Service
public class ThymeleafEmailTemplateService
        implements EmailTemplateUseCase {


    private final TemplateEngine templateEngine;
    private final String appName;
    private final String emailCodeExpiration;
    private final String mfaChallengeExpiration;
    private final String appUrl;

    public ThymeleafEmailTemplateService(
            TemplateEngine templateEngine,
            @Value("${spring.application.name}") String appName,
            @Value("${app.email.frontend-url}") String frontendUrl,
            TokenPolicy tokenPolicy
    ) {
        this.templateEngine = templateEngine;
        this.appName = appName;
        this.appUrl = frontendUrl.replaceAll("/+$", "");
        this.emailCodeExpiration = humanize(tokenPolicy.emailCodeTtl());
        this.mfaChallengeExpiration = humanize(tokenPolicy.mfaChallengeTtl());
    }

    /**
     * Todo template recebe o nome da aplicação (APP_NAME) e a validade real dos códigos,
     * para o texto do e-mail acompanhar EMAIL_CODE_EXPIRATION_TIME e MFA_CHALLENGE_EXPIRATION_TIME.
     */
    private Context newContext() {
        Context context = new Context();
        context.setVariable("appName", appName);
        // Logo em PNG (Gmail e Outlook não mostram SVG), servida pelo próprio front
        context.setVariable("appUrl", appUrl);
        context.setVariable("logoUrl", appUrl + "/email/olimpo-logo.png");
        context.setVariable("signInUrl", appUrl + "/sign-in");
        context.setVariable("forgotPasswordUrl", appUrl + "/forgot-password");
        context.setVariable("emailCodeExpiration", emailCodeExpiration);
        context.setVariable("mfaChallengeExpiration", mfaChallengeExpiration);
        return context;
    }

    /** Ex.: 10m -> "10 minutes", 1h30m -> "1 hour 30 minutes", 1d -> "1 day". */
    static String humanize(Duration duration) {
        long seconds = duration.toSeconds();
        StringJoiner parts = new StringJoiner(" ");
        append(parts, seconds / 86_400, "day");
        append(parts, seconds % 86_400 / 3_600, "hour");
        append(parts, seconds % 3_600 / 60, "minute");
        append(parts, seconds % 60, "second");
        return parts.length() == 0 ? "0 seconds" : parts.toString();
    }

    private static void append(StringJoiner parts, long amount, String unit) {
        if (amount > 0) {
            parts.add(amount + " " + unit + (amount == 1 ? "" : "s"));
        }
    }



    @Override
    public String buildVerificationEmail(String otpCode) {

        Context context = newContext();

        context.setVariable(
                "otpCode",
                otpCode
        );
        
        



        return templateEngine.process(
                "verification-email",
                context
        );
    }

    @Override
    public String buildPasswordChangedEmail(String name) {

        Context context = newContext();

        context.setVariable(
                "name",
                name
        );

        return templateEngine.process(
                "password-changed-email",
                context
        );
    }

    @Override
    public String buildMfaEnabledEmail(String name) {

        Context context = newContext();

        context.setVariable(
                "name",
                name
        );

        return templateEngine.process(
                "mfa-enabled-email",
                context
        );
    }

    @Override
    public String buildMfaResetEmail(String name) {

        Context context = newContext();

        context.setVariable(
                "name",
                name
        );

        return templateEngine.process(
                "mfa-reset-email",
                context
        );
    }

    @Override
    public String buildMfaSetupCodeEmail(String name, String otpCode) {

        Context context = newContext();

        context.setVariable(
                "name",
                name
        );

        context.setVariable(
                "otpCode",
                otpCode
        );

        return templateEngine.process(
                "mfa-setup-code-email",
                context
        );
    }

    @Override
    public String buildAccountCreatedEmail(String name) {
        Context context = newContext();
        context.setVariable("name", name);



        return templateEngine.process(
                "account-created-email",
                context
        );
    }

    @Override
    public String buildNewLoginEmail(
            String name,
            String device,
            String ip,
            String dateTime
    ) {

        Context context = newContext();

        context.setVariable(
                "name",
                name
        );

        context.setVariable(
                "device",
                device
        );

        context.setVariable(
                "ip",
                ip
        );

        context.setVariable(
                "dateTime",
                dateTime
        );



        return templateEngine.process(
                "new-login-email",
                context
        );
    }

    @Override
    public String buildResetPasswordEmail(String otpCode) {

        Context context = newContext();

        context.setVariable(
                "otpCode",
                otpCode
        );

        return templateEngine.process(
                "reset-password-email",
                context
        );
    }


}