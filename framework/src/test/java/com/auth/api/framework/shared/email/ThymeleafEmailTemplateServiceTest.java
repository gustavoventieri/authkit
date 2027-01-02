package com.auth.api.framework.shared.email;

import com.auth.api.core.auth.domain.TokenPolicy;
import org.junit.jupiter.api.Test;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ThymeleafEmailTemplateServiceTest {

    private final ThymeleafEmailTemplateService service = new ThymeleafEmailTemplateService(
            engine(),
            "AuthKit",
            "https://olimpo.example.com/",
            new TokenPolicy(Duration.ofDays(30), Duration.ofMinutes(7), 5, Duration.ofMinutes(15), Duration.ofSeconds(60))
    );

    @Test
    void humanizesDurations() {
        assertEquals("10 minutes", ThymeleafEmailTemplateService.humanize(Duration.ofMinutes(10)));
        assertEquals("1 minute", ThymeleafEmailTemplateService.humanize(Duration.ofMinutes(1)));
        assertEquals("1 hour 30 minutes", ThymeleafEmailTemplateService.humanize(Duration.ofMinutes(90)));
        assertEquals("2 days", ThymeleafEmailTemplateService.humanize(Duration.ofDays(2)));
        assertEquals("45 seconds", ThymeleafEmailTemplateService.humanize(Duration.ofSeconds(45)));
    }

    @Test
    void codeEmailsShowTheConfiguredLifetime() {
        assertTrue(service.buildVerificationEmail("123456").contains("15 minutes"));
        assertTrue(service.buildResetPasswordEmail("123456").contains("15 minutes"));
        assertTrue(service.buildMfaSetupCodeEmail("Jane", "123456").contains("7 minutes"));
    }

    @Test
    void emailsShowTheLogoAndLinkToTheFront() {
        String html = service.buildAccountCreatedEmail("Jane");
        // A barra final do APP_FRONTEND_URL não duplica nos links
        assertTrue(html.contains("https://olimpo.example.com/email/olimpo-logo.png"));
        assertTrue(html.contains("https://olimpo.example.com/sign-in"));
        assertFalse(html.contains("temporary password:"), "the password never goes by email");
    }

    @Test
    void passwordChangedEmailSaysEverySessionWasSignedOut() {
        assertTrue(service.buildPasswordChangedEmail("Jane").contains("every session was signed out"));
    }

    @Test
    void everyTemplateRendersWithTheAppNameAndNoPlaceholders() {
        List<String> emails = List.of(
                service.buildVerificationEmail("123456"),
                service.buildPasswordChangedEmail("Jane"),
                service.buildMfaEnabledEmail("Jane"),
                service.buildMfaResetEmail("Jane"),
                service.buildMfaSetupCodeEmail("Jane", "123456"),
                service.buildAccountCreatedEmail("Jane"),
                service.buildNewLoginEmail("Jane", "Firefox", "1.2.3.4", "Jan 5, 2026 at 14:30 UTC"),
                service.buildResetPasswordEmail("123456")
        );

        for (String html : emails) {
            assertTrue(html.contains("AuthKit"));
            assertTrue(html.contains("lang=\"en\""));
            assertFalse(html.contains("${"), "unrendered expression");
            assertFalse(html.contains("[["), "unrendered inline expression");
        }
    }

    private static SpringTemplateEngine engine() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");

        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        return engine;
    }
}
