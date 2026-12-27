package com.auth.api.core.auth.application.service.emailVerification;

import com.auth.api.core.auth.application.port.in.emailVerification.GenerateEmailVerificationTokenUseCase;
import com.auth.api.core.auth.application.port.in.emailVerification.HashEmailVerificationTokenUseCase;
import com.auth.api.core.auth.application.port.out.EmailVerificationTokenPort;
import com.auth.api.core.auth.domain.EmailVerificationTokenDomain;
import com.auth.api.core.auth.domain.TokenPolicy;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailTemplateUseCase;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

import static com.auth.api.core.support.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class ResendEmailVerificationCodeServiceTest {

    private static final String EMAIL = "jane@example.com";

    private UserAuthenticationPersistencePort users;
    private EmailVerificationTokenPort tokens;
    private EmailPort email;
    private ResendEmailVerificationCodeService service;

    @BeforeEach
    void setUp() {
        users = mock(UserAuthenticationPersistencePort.class);
        tokens = mock(EmailVerificationTokenPort.class);
        email = mock(EmailPort.class);
        GenerateEmailVerificationTokenUseCase generate = mock(GenerateEmailVerificationTokenUseCase.class);
        HashEmailVerificationTokenUseCase hash = mock(HashEmailVerificationTokenUseCase.class);
        when(generate.execute()).thenReturn("123456");
        when(hash.execute("123456")).thenReturn("hashed-code");

        service = new ResendEmailVerificationCodeService(users, tokens, generate, hash, email,
                mock(EmailTemplateUseCase.class), directTransactions(),
                new TokenPolicy(Duration.ofDays(30), Duration.ofMinutes(5), 5, Duration.ofMinutes(10), Duration.ofSeconds(60)));
    }

    @Test
    void replacesThePreviousCodeAndSendsANewOne() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(activeUser().toBuilder().isVerified(false).build()));
        when(tokens.findByUserId(USER_ID)).thenReturn(Optional.of(tokenCreatedAt(LocalDateTime.now().minusMinutes(5))));

        assertEquals(ResendEmailVerificationCodeService.MESSAGE, service.execute(EMAIL));

        InOrder order = inOrder(tokens, email);
        order.verify(tokens).deleteByUserId(USER_ID);
        order.verify(tokens).save(argThat(token -> token.otpCode().equals("hashed-code")));
        order.verify(email).send(any());
    }

    @Test
    void doesNothingWhenACodeWasJustSent() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(activeUser().toBuilder().isVerified(false).build()));
        when(tokens.findByUserId(USER_ID)).thenReturn(Optional.of(tokenCreatedAt(LocalDateTime.now().minusSeconds(10))));

        assertEquals(ResendEmailVerificationCodeService.MESSAGE, service.execute(EMAIL));
        verify(tokens, never()).save(any());
        verifyNoInteractions(email);
    }

    @Test
    void unknownOrVerifiedAccountsGetTheSameAnswerWithoutAnEmail() {
        when(users.findByEmail("ghost@example.com")).thenReturn(Optional.empty());
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(activeUser()));

        assertEquals(ResendEmailVerificationCodeService.MESSAGE, service.execute("ghost@example.com"));
        assertEquals(ResendEmailVerificationCodeService.MESSAGE, service.execute(EMAIL));
        verifyNoInteractions(email);
        verify(tokens, never()).save(any());
    }

    private static EmailVerificationTokenDomain tokenCreatedAt(LocalDateTime createdAt) {
        return EmailVerificationTokenDomain.create(USER_ID, "old", Duration.ofMinutes(10)).toBuilder()
                .createdAt(createdAt)
                .build();
    }
}
