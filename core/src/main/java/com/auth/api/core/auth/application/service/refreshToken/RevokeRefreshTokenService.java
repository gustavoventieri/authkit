package com.auth.api.core.auth.application.service.refreshToken;

import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.application.port.in.refreshToken.RevokeRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.domain.RefreshTokenDomain;
import com.auth.api.core.shared.exception.BusinessException;

public class RevokeRefreshTokenService implements RevokeRefreshTokenUseCase {

    private final RefreshTokenPersistencePort refreshTokenRepositoryPort;
    private final AccessTokenBlacklistPort accessTokenBlacklistPort;

    public RevokeRefreshTokenService(
            RefreshTokenPersistencePort refreshTokenRepositoryPort,
            AccessTokenBlacklistPort accessTokenBlacklistPort
    ) {
        this.refreshTokenRepositoryPort = refreshTokenRepositoryPort;
        this.accessTokenBlacklistPort = accessTokenBlacklistPort;
    }

    @Override
    public void execute(String sessionId, String userId) {

        RefreshTokenDomain refreshToken =
                refreshTokenRepositoryPort
                        .findByPublicIdAndUserId(sessionId, userId)
                        .orElseThrow(() ->
                                new BusinessException("Session not found")
                        );

        if (refreshToken.isRevoked()) {
            throw new BusinessException("Session already revoked");
        }

        // Blacklist antes do banco: se o Redis falhar, nada muda e a revogação pode ser repetida
        accessTokenBlacklistPort.revokeSession(refreshToken.publicId());
        refreshTokenRepositoryPort.save(
                refreshToken.revoke()
        );
    }
}