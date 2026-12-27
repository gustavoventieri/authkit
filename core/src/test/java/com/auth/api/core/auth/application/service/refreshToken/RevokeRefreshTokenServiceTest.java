package com.auth.api.core.auth.application.service.refreshToken;

import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.domain.RefreshTokenDomain;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.shared.exception.ServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.Optional;

import static com.auth.api.core.support.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class RevokeRefreshTokenServiceTest {

    private RefreshTokenPersistencePort refreshTokens;
    private AccessTokenBlacklistPort blacklist;
    private RevokeRefreshTokenService service;

    @BeforeEach
    void setUp() {
        refreshTokens = mock(RefreshTokenPersistencePort.class);
        blacklist = mock(AccessTokenBlacklistPort.class);
        service = new RevokeRefreshTokenService(refreshTokens, blacklist);
    }

    @Test
    void blacklistsTheSessionBeforeRevokingItInTheDatabase() {
        when(refreshTokens.findByPublicIdAndUserId(SESSION_ID, USER_ID)).thenReturn(Optional.of(activeSession()));

        service.execute(SESSION_ID, USER_ID);

        InOrder order = inOrder(blacklist, refreshTokens);
        order.verify(blacklist).revokeSession(SESSION_ID);
        order.verify(refreshTokens).save(argThat(RefreshTokenDomain::isRevoked));
    }

    @Test
    void doesNotTouchTheDatabaseWhenTheBlacklistIsUnavailable() {
        when(refreshTokens.findByPublicIdAndUserId(SESSION_ID, USER_ID)).thenReturn(Optional.of(activeSession()));
        doThrow(new ServiceUnavailableException("down", null)).when(blacklist).revokeSession(any());

        assertThrows(ServiceUnavailableException.class, () -> service.execute(SESSION_ID, USER_ID));
        verify(refreshTokens, never()).save(any());
    }

    @Test
    void sessionOfAnotherUserIsNotFound() {
        when(refreshTokens.findByPublicIdAndUserId(SESSION_ID, "someone-else")).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> service.execute(SESSION_ID, "someone-else"));
        verifyNoInteractions(blacklist);
    }
}
