package com.auth.api.framework.shared.email;

import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.framework.shared.email.config.EmailSenderConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;

class EmailSenderConfigTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ConfigurationPropertiesAutoConfiguration.class, ValidationAutoConfiguration.class))
            .withUserConfiguration(EmailSenderConfig.class);

    @Test
    void smtpNeedsOnlyTheMailVariables() {
        runner.withPropertyValues(
                        "app.email.provider=smtp",
                        "app.email.smtp.host=smtp.example.com",
                        "app.email.smtp.port=587",
                        "app.email.smtp.username=user",
                        "app.email.smtp.password=secret",
                        // Sem RESEND_*: não podem ser lidas com smtp
                        "app.email.resend.api-key=${RESEND_API_KEY}",
                        "app.email.resend.from=${RESEND_FROM}")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(EmailPort.class)).isInstanceOf(AsyncEmailSender.class);
                    assertThat(((AsyncEmailSender) context.getBean(EmailPort.class)).delegate()).isInstanceOf(SmtpEmailAdapter.class);
                    assertThat(context).hasSingleBean(JavaMailSender.class);
                });
    }

    @Test
    void resendNeedsOnlyTheResendVariables() {
        runner.withPropertyValues(
                        "app.email.provider=RESEND",
                        "app.email.resend.api-key=re_test",
                        "app.email.resend.from=Olimpo <no-reply@example.com>",
                        // Sem MAIL_*: não podem ser lidas com resend
                        "app.email.smtp.host=${MAIL_HOST}",
                        "app.email.smtp.port=${MAIL_PORT}")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(EmailPort.class)).isInstanceOf(AsyncEmailSender.class);
                    assertThat(((AsyncEmailSender) context.getBean(EmailPort.class)).delegate()).isInstanceOf(ResendEmailAdapter.class);
                    assertThat(context).doesNotHaveBean(JavaMailSender.class);
                });
    }

    @Test
    void resendWithoutApiKeyFailsAtStartup() {
        runner.withPropertyValues("app.email.provider=resend", "app.email.resend.api-key=", "app.email.resend.from=a@example.com")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void unknownProviderFailsAtStartup() {
        runner.withPropertyValues("app.email.provider=carrier-pigeon").run(context -> assertThat(context).hasFailed());
    }

    @Test
    void missingProviderFailsAtStartup() {
        runner.run(context -> assertThat(context).hasFailed());
    }
}
