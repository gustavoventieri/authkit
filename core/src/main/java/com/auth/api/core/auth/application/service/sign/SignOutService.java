package com.auth.api.core.auth.application.service.sign;

import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.application.port.in.refreshToken.HashRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.in.sign.SignOutUseCase;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.domain.RefreshTokenDomain;
import com.auth.api.core.shared.exception.BusinessException;

public class SignOutService implements SignOutUseCase {

    private final RefreshTokenPersistencePort refreshTokenRepositoryPort;
    private final HashRefreshTokenUseCase hashRefreshTokenUseCase;
    private final AccessTokenBlacklistPort accessTokenBlacklistPort;

    public SignOutService(
            RefreshTokenPersistencePort refreshTokenRepositoryPort,
            HashRefreshTokenUseCase hashRefreshTokenUseCase,
            AccessTokenBlacklistPort accessTokenBlacklistPort
    ) {
        this.refreshTokenRepositoryPort = refreshTokenRepositoryPort;
        this.hashRefreshTokenUseCase = hashRefreshTokenUseCase;
        this.accessTokenBlacklistPort = accessTokenBlacklistPort;
    }

    @Override
    public void execute(String refreshToken) {

        RefreshTokenDomain storedToken = refreshTokenRepositoryPort
                .findRefreshTokenByHashRefreshToken(hashRefreshTokenUseCase.execute(refreshToken))
                .orElseThrow(() -> new BusinessException("Invalid refresh token"));

        if (storedToken.isRevoked()) {
            return;
        }

        // Blacklist antes do banco: se o Redis falhar, nada muda e o logout pode ser repetido
        accessTokenBlacklistPort.revokeSession(storedToken.publicId());
        refreshTokenRepositoryPort.save(storedToken.revoke());
    }
}
