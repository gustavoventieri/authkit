package com.auth.api.core.auth.application.service.mfa;

import com.auth.api.core.auth.application.port.out.*;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailTemplateUseCase;
import com.auth.api.core.shared.exception.ServiceUnavailableException;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.Optional;

import static com.auth.api.core.support.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AdminResetMfaServiceTest {

    private UserAuthenticationPersistencePort users;
    private UserTotpPersistencePort totps;
    private RefreshTokenPersistencePort refreshTokens;
    private AccessTokenBlacklistPort blacklist;
    private EmailPort email;
    private AdminResetMfaService service;

    @BeforeEach
    void setUp() {
        users = mock(UserAuthenticationPersistencePort.class);
        totps = mock(UserTotpPersistencePort.class);
        refreshTokens = mock(RefreshTokenPersistencePort.class);
        blacklist = mock(AccessTokenBlacklistPort.class);
        email = mock(EmailPort.class);
        when(users.findById(USER_ID)).thenReturn(Optional.of(activeUser()));
        service = new AdminResetMfaService(
                users,
                totps,
                mock(RecoveryCodePersistencePort.class),
                mock(MfaChallengePersistencePort.class),
                refreshTokens,
                directTransactions(),
                email,
                mock(EmailTemplateUseCase.class),
                blacklist
        );
    }

    @Test
    void blacklistsEveryAccessTokenBeforeRevokingTheSessions() {
        service.execute("admin-1", USER_ID, "lost phone");

        InOrder order = inOrder(blacklist, refreshTokens);
        order.verify(blacklist).revokeAllForUser(USER_ID);
        order.verify(refreshTokens).revokeAllActiveByUserId(USER_ID);
    }

    @Test
    void nothingChangesWhenTheBlacklistIsUnavailable() {
        doThrow(new ServiceUnavailableException("down", null)).when(blacklist).revokeAllForUser(any());

        assertThrows(ServiceUnavailableException.class, () -> service.execute("admin-1", USER_ID, "lost phone"));

        verify(users, never()).save(any());
        verifyNoInteractions(totps, refreshTokens, email);
    }
}
