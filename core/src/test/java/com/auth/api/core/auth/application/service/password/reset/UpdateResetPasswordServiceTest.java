package com.auth.api.core.auth.application.service.password.reset;

import com.auth.api.core.auth.application.dto.response.ValidResetPasswordToken;
import com.auth.api.core.auth.application.port.in.password.HashPasswordUseCase;
import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.application.port.out.ResetPasswordVerificationTokenPersistencePort;
import com.auth.api.core.auth.domain.ResetPasswordVerificationTokenDomain;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailTemplateUseCase;
import com.auth.api.core.shared.exception.ServiceUnavailableException;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.Duration;

import static com.auth.api.core.support.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class UpdateResetPasswordServiceTest {

    private UserAuthenticationPersistencePort users;
    private RefreshTokenPersistencePort refreshTokens;
    private AccessTokenBlacklistPort blacklist;
    private UpdateResetPasswordService service;

    @BeforeEach
    void setUp() {
        users = mock(UserAuthenticationPersistencePort.class);
        refreshTokens = mock(RefreshTokenPersistencePort.class);
        blacklist = mock(AccessTokenBlacklistPort.class);

        ResetPasswordTokenValidator validator = mock(ResetPasswordTokenValidator.class);
        when(validator.validate("jane@example.com", "123456")).thenReturn(new ValidResetPasswordToken(
                activeUser(),
                ResetPasswordVerificationTokenDomain.create(USER_ID, "otp-hash", Duration.ofMinutes(10))
        ));
        HashPasswordUseCase hashPassword = mock(HashPasswordUseCase.class);
        when(hashPassword.execute("new-password")).thenReturn("new-hash");

        service = new UpdateResetPasswordService(
                validator,
                users,
                mock(ResetPasswordVerificationTokenPersistencePort.class),
                hashPassword,
                directTransactions(),
                mock(EmailPort.class),
                mock(EmailTemplateUseCase.class),
                refreshTokens,
                blacklist
        );
    }

    @Test
    void endsEverySessionWhenThePasswordChanges() {
        service.execute("jane@example.com", "123456", "new-password");

        InOrder order = inOrder(blacklist, users, refreshTokens);
        order.verify(blacklist).revokeAllForUser(USER_ID);
        order.verify(users).save(argThat(user -> "new-hash".equals(user.password())));
        order.verify(refreshTokens).revokeAllActiveByUserId(USER_ID);
    }

    @Test
    void passwordIsNotChangedWhenTheBlacklistIsUnavailable() {
        doThrow(new ServiceUnavailableException("down", null)).when(blacklist).revokeAllForUser(any());

        assertThrows(ServiceUnavailableException.class,
                () -> service.execute("jane@example.com", "123456", "new-password"));

        verify(users, never()).save(any());
        verifyNoInteractions(refreshTokens);
    }
}
