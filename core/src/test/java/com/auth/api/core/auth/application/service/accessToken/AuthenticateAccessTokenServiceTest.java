package com.auth.api.core.auth.application.service.accessToken;

import com.auth.api.core.auth.application.port.in.accessToken.VerifyAccessTokenUseCase;
import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.domain.AccessTokenClaims;
import com.auth.api.core.shared.enumerated.Roles;
import com.auth.api.core.shared.exception.ServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthenticateAccessTokenServiceTest {

    private final AccessTokenClaims claims =
            new AccessTokenClaims("user-1", Roles.USER, "session-1", Instant.parse("2026-01-01T00:00:00Z"));

    private VerifyAccessTokenUseCase verifier;
    private AccessTokenBlacklistPort blacklist;
    private AuthenticateAccessTokenService service;

    @BeforeEach
    void setUp() {
        verifier = mock(VerifyAccessTokenUseCase.class);
        blacklist = mock(AccessTokenBlacklistPort.class);
        service = new AuthenticateAccessTokenService(verifier, blacklist);
    }

    @Test
    void returnsClaimsWhenTokenIsValidAndNotRevoked() {
        when(verifier.execute("token")).thenReturn(Optional.of(claims));
        when(blacklist.isRevoked("session-1", "user-1", claims.issuedAt())).thenReturn(false);

        assertEquals(Optional.of(claims), service.execute("token"));
    }

    @Test
    void returnsEmptyWhenTokenIsRevoked() {
        when(verifier.execute("token")).thenReturn(Optional.of(claims));
        when(blacklist.isRevoked("session-1", "user-1", claims.issuedAt())).thenReturn(true);

        assertTrue(service.execute("token").isEmpty());
    }

    @Test
    void invalidTokenNeverReachesTheBlacklist() {
        when(verifier.execute("garbage")).thenReturn(Optional.empty());

        assertTrue(service.execute("garbage").isEmpty());
        verifyNoInteractions(blacklist);
    }

    @Test
    void propagatesBlacklistUnavailability() {
        when(verifier.execute("token")).thenReturn(Optional.of(claims));
        when(blacklist.isRevoked(any(), any(), any()))
                .thenThrow(new ServiceUnavailableException("down", null));

        assertThrows(ServiceUnavailableException.class, () -> service.execute("token"));
    }
}
