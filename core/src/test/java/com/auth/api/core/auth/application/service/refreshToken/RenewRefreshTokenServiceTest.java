package com.auth.api.core.auth.application.service.refreshToken;

import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.auth.application.dto.response.AuthResponse;
import com.auth.api.core.auth.application.port.in.accessToken.GenerateAccessTokenUseCase;
import com.auth.api.core.auth.application.port.in.refreshToken.HashRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.domain.RefreshTokenDomain;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.List;
import java.util.Optional;

import static com.auth.api.core.support.TestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class RenewRefreshTokenServiceTest {

    private RefreshTokenPersistencePort refreshTokens;
    private UserAuthenticationPersistencePort users;
    private GenerateAccessTokenUseCase generateAccessToken;
    private AccessTokenBlacklistPort blacklist;
    private PermissionPersistencePort permissions;
    private RenewRefreshTokenService service;

    @BeforeEach
    void setUp() {
        refreshTokens = mock(RefreshTokenPersistencePort.class);
        users = mock(UserAuthenticationPersistencePort.class);
        generateAccessToken = mock(GenerateAccessTokenUseCase.class);
        blacklist = mock(AccessTokenBlacklistPort.class);
        permissions = mock(PermissionPersistencePort.class);
        HashRefreshTokenUseCase hash = mock(HashRefreshTokenUseCase.class);
        when(hash.execute("raw")).thenReturn("hash");
        when(refreshTokens.findRefreshTokenByHashRefreshToken("hash")).thenReturn(Optional.of(activeSession()));
        service = new RenewRefreshTokenService(refreshTokens, users, generateAccessToken, hash, blacklist, permissions);
    }

    @Test
    void newAccessTokenCarriesTheSessionIdAndCurrentPermissions() {
        when(users.findById(USER_ID)).thenReturn(Optional.of(activeUser()));
        when(permissions.findByUserId(USER_ID)).thenReturn(List.of(
                new PermissionDomain(1L, "arts"),
                new PermissionDomain(2L, "financial")
        ));
        when(generateAccessToken.execute(USER_ID, "USER", List.of("arts", "financial"), SESSION_ID, false)).thenReturn("access");

        AuthResponse response = service.execute("raw");

        assertEquals("access", response.accessToken());
        verifyNoInteractions(blacklist);
    }

    @Test
    void deactivatedUserHasTheSessionBlacklistedAndRevoked() {
        when(users.findById(USER_ID)).thenReturn(Optional.of(activeUser().toBuilder().isActive(false).build()));

        assertThrows(BusinessException.class, () -> service.execute("raw"));

        InOrder order = inOrder(blacklist, refreshTokens);
        order.verify(blacklist).revokeSession(SESSION_ID);
        order.verify(refreshTokens).save(argThat(RefreshTokenDomain::isRevoked));
        verifyNoInteractions(generateAccessToken);
    }
}
