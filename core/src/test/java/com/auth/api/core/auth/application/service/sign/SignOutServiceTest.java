package com.auth.api.core.auth.application.service.sign;

import com.auth.api.core.auth.application.port.in.refreshToken.HashRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.domain.RefreshTokenDomain;
import com.auth.api.core.shared.exception.ServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.LocalDateTime;
import java.util.Optional;

import static com.auth.api.core.support.TestFixtures.SESSION_ID;
import static com.auth.api.core.support.TestFixtures.activeSession;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class SignOutServiceTest {

    private RefreshTokenPersistencePort refreshTokens;
    private AccessTokenBlacklistPort blacklist;
    private SignOutService service;

    @BeforeEach
    void setUp() {
        refreshTokens = mock(RefreshTokenPersistencePort.class);
        blacklist = mock(AccessTokenBlacklistPort.class);
        HashRefreshTokenUseCase hash = mock(HashRefreshTokenUseCase.class);
        when(hash.execute("raw")).thenReturn("hash");
        service = new SignOutService(refreshTokens, hash, blacklist);
    }

    @Test
    void blacklistsTheSessionBeforeRevokingItInTheDatabase() {
        when(refreshTokens.findRefreshTokenByHashRefreshToken("hash")).thenReturn(Optional.of(activeSession()));

        service.execute("raw");

        InOrder order = inOrder(blacklist, refreshTokens);
        order.verify(blacklist).revokeSession(SESSION_ID);
        order.verify(refreshTokens).save(argThat(RefreshTokenDomain::isRevoked));
    }

    @Test
    void doesNotTouchTheDatabaseWhenTheBlacklistIsUnavailable() {
        when(refreshTokens.findRefreshTokenByHashRefreshToken("hash")).thenReturn(Optional.of(activeSession()));
        doThrow(new ServiceUnavailableException("down", null)).when(blacklist).revokeSession(any());

        assertThrows(ServiceUnavailableException.class, () -> service.execute("raw"));
        verify(refreshTokens, never()).save(any());
    }

    @Test
    void alreadyRevokedSessionIsANoOp() {
        RefreshTokenDomain revoked = activeSession().toBuilder().revokedAt(LocalDateTime.now()).build();
        when(refreshTokens.findRefreshTokenByHashRefreshToken("hash")).thenReturn(Optional.of(revoked));

        service.execute("raw");

        verifyNoInteractions(blacklist);
        verify(refreshTokens, never()).save(any());
    }
}
