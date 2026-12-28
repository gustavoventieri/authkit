package com.auth.api.framework.shared.email.config;

import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.framework.shared.email.AsyncEmailSender;
import com.auth.api.framework.shared.email.ResendEmailAdapter;
import com.auth.api.framework.shared.email.SmtpEmailAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Properties;

/**
 * Escolhe por onde os e-mails saem (EMAIL_PROVIDER). Cada provedor só lê as próprias variáveis:
 * com resend, as MAIL_* não precisam existir, e com smtp, as RESEND_*. Os dois enviam em segundo
 * plano (AsyncEmailSender); o close() dele, inferido pelo Spring, termina a fila no desligamento.
 */
@Configuration
@EnableConfigurationProperties(EmailProperties.class)
public class EmailSenderConfig {

    private static final String PROVIDER = "app.email.provider";

    @Configuration
    @ConditionalOnProperty(name = PROVIDER, havingValue = "smtp")
    @EnableConfigurationProperties(SmtpEmailProperties.class)
    static class Smtp {

        @Bean
        JavaMailSender javaMailSender(SmtpEmailProperties properties) {
            JavaMailSenderImpl sender = new JavaMailSenderImpl();
            sender.setHost(properties.host());
            sender.setPort(properties.port());
            sender.setUsername(properties.username());
            sender.setPassword(properties.password());
            sender.setDefaultEncoding(StandardCharsets.UTF_8.name());

            Properties mail = sender.getJavaMailProperties();
            mail.put("mail.smtp.auth", "true");
            mail.put("mail.smtp.starttls.enable", "true");
            mail.put("mail.smtp.starttls.required", "true");
            // Sem isso o JavaMail espera para sempre um servidor que não responde
            mail.put("mail.smtp.connectiontimeout", "10000");
            mail.put("mail.smtp.timeout", "15000");
            mail.put("mail.smtp.writetimeout", "15000");
            return sender;
        }

        @Bean
        EmailPort smtpEmailAdapter(JavaMailSender javaMailSender) {
            return new AsyncEmailSender(new SmtpEmailAdapter(javaMailSender));
        }
    }

    @Configuration
    @ConditionalOnProperty(name = PROVIDER, havingValue = "resend")
    @EnableConfigurationProperties(ResendEmailProperties.class)
    static class Resend {

        private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
        private static final Duration READ_TIMEOUT = Duration.ofSeconds(15);

        @Bean
        EmailPort resendEmailAdapter(ResendEmailProperties properties) {
            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
            requestFactory.setConnectTimeout(CONNECT_TIMEOUT);
            requestFactory.setReadTimeout(READ_TIMEOUT);
            return new AsyncEmailSender(new ResendEmailAdapter(properties, RestClient.builder().requestFactory(requestFactory)));
        }
    }
}
