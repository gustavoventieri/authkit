package com.auth.api.core.auth.application.service.refreshToken;

import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.application.dto.response.AuthResponse;
import com.auth.api.core.auth.application.port.in.accessToken.GenerateAccessTokenUseCase;
import com.auth.api.core.auth.application.port.in.refreshToken.HashRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.in.refreshToken.RenewRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.domain.RefreshTokenDomain;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import com.auth.api.core.user.domain.UserDomain;

import java.util.List;

public class RenewRefreshTokenService implements RenewRefreshTokenUseCase {

    private final RefreshTokenPersistencePort refreshTokenRepositoryPort;
    private final UserAuthenticationPersistencePort userAuthenticationPersistencePort;
    private final GenerateAccessTokenUseCase generateAccessTokenUseCase;
    private final HashRefreshTokenUseCase hashRefreshTokenUseCase;
    private final AccessTokenBlacklistPort accessTokenBlacklistPort;
    private final PermissionPersistencePort permissionPersistencePort;

    public RenewRefreshTokenService(
            RefreshTokenPersistencePort refreshTokenRepositoryPort,
            UserAuthenticationPersistencePort userAuthenticationPersistencePort,
            GenerateAccessTokenUseCase generateAccessTokenUseCase,
            HashRefreshTokenUseCase hashRefreshTokenUseCase,
            AccessTokenBlacklistPort accessTokenBlacklistPort,
            PermissionPersistencePort permissionPersistencePort
    ) {
        this.refreshTokenRepositoryPort = refreshTokenRepositoryPort;
        this.userAuthenticationPersistencePort = userAuthenticationPersistencePort;
        this.generateAccessTokenUseCase = generateAccessTokenUseCase;
        this.hashRefreshTokenUseCase = hashRefreshTokenUseCase;
        this.accessTokenBlacklistPort = accessTokenBlacklistPort;
        this.permissionPersistencePort = permissionPersistencePort;
    }

    @Override
    public AuthResponse execute(String refreshToken) {

        RefreshTokenDomain storedToken = refreshTokenRepositoryPort
                .findRefreshTokenByHashRefreshToken(hashRefreshTokenUseCase.execute(refreshToken))
                .orElseThrow(() -> new NotFoundException("Invalid refresh token"));

        if (storedToken.isRevoked()) {
            throw new BusinessException("Refresh token revoked");
        }

        if (storedToken.isExpired()) {
            refreshTokenRepositoryPort.save(storedToken.revoke());
            throw new BusinessException("Refresh token expired");
        }

        UserDomain userDomain = userAuthenticationPersistencePort.findById(storedToken.userId())
                .orElseThrow(() -> new NotFoundException("User Not Found"));

        // O refresh token pode durar 30 dias: sem esta checagem, um usuário desativado
        // continuaria renovando o access token até ele expirar. A sessão é revogada para que
        // reativar o usuário não "ressuscite" sessões antigas.
        if (!userDomain.isActiveAndVerified()) {
            // Derruba também os access tokens ainda válidos desta sessão
            accessTokenBlacklistPort.revokeSession(storedToken.publicId());
            refreshTokenRepositoryPort.save(storedToken.revoke());
            throw new BusinessException("User not Active");
        }

        String accessToken = generateAccessTokenUseCase.execute(userDomain.id(), userDomain.role().name(),
                permissionNames(userDomain.id()), storedToken.publicId(), userDomain.mustChangePassword());

        return new AuthResponse(accessToken, refreshToken);
    }

    private List<String> permissionNames(String userId) {
        return permissionPersistencePort.findByUserId(userId).stream()
                .map(PermissionDomain::name)
                .toList();
    }
}
