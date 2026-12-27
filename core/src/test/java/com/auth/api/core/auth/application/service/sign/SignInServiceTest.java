package com.auth.api.core.auth.application.service.sign;

import com.auth.api.core.auth.application.port.in.mfa.IssueMfaChallengeUseCase;
import com.auth.api.core.auth.application.port.in.password.ComparePasswordUseCase;
import com.auth.api.core.auth.application.port.in.password.HashPasswordUseCase;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.auth.api.core.support.TestFixtures.activeUser;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SignInServiceTest {

    private static final String EMAIL = "jane@example.com";

    private UserAuthenticationPersistencePort users;
    private ComparePasswordUseCase comparePassword;
    private IssueMfaChallengeUseCase issueChallenge;
    private SignInService service;

    @BeforeEach
    void setUp() {
        users = mock(UserAuthenticationPersistencePort.class);
        comparePassword = mock(ComparePasswordUseCase.class);
        issueChallenge = mock(IssueMfaChallengeUseCase.class);
        HashPasswordUseCase hashPassword = mock(HashPasswordUseCase.class);
        when(hashPassword.execute(anyString())).thenReturn("dummy-hash");
        service = new SignInService(users, comparePassword, issueChallenge, hashPassword);
    }

    @Test
    void unverifiedAccountWithWrongPasswordLooksLikeInvalidCredentials() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(activeUser().toBuilder().isVerified(false).build()));
        when(comparePassword.execute("wrong", "hashed")).thenReturn(false);

        NotFoundException error = assertThrows(NotFoundException.class, () -> service.execute(EMAIL, "wrong"));
        assertEquals("Email or Password Invalid", error.getMessage());
    }

    @Test
    void unverifiedAccountIsOnlyRevealedWithTheRightPassword() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(activeUser().toBuilder().isVerified(false).build()));
        when(comparePassword.execute("right", "hashed")).thenReturn(true);

        BusinessException error = assertThrows(BusinessException.class, () -> service.execute(EMAIL, "right"));
        assertEquals("Email not verified yet", error.getMessage());
    }

    @Test
    void unknownEmailStillRunsAPasswordComparison() {
        when(users.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.execute("ghost@example.com", "whatever"));
        verify(comparePassword).execute("whatever", "dummy-hash");
        verifyNoInteractions(issueChallenge);
    }

    @Test
    void validCredentialsIssueTheMfaChallenge() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(activeUser()));
        when(comparePassword.execute("right", "hashed")).thenReturn(true);

        service.execute(EMAIL, "right");

        verify(issueChallenge).execute(any(), eq(false));
    }
}
