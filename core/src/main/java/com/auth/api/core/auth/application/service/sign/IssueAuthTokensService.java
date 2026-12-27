package com.auth.api.core.auth.application.service.sign;

import com.auth.api.core.auth.domain.TokenPolicy;
import com.auth.api.core.auth.application.dto.response.AuthResponse;
import com.auth.api.core.auth.application.port.in.accessToken.GenerateAccessTokenUseCase;
import com.auth.api.core.auth.application.port.in.refreshToken.GenerateRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.in.refreshToken.HashRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.in.sign.IssueAuthTokensUseCase;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.domain.RefreshTokenDomain;
import com.auth.api.core.user.domain.UserDomain;

public class IssueAuthTokensService implements IssueAuthTokensUseCase {

    private final GenerateAccessTokenUseCase generateAccessTokenUseCase;
    private final GenerateRefreshTokenUseCase generateRefreshTokenUseCase;
    private final HashRefreshTokenUseCase hashRefreshTokenUseCase;
    private final RefreshTokenPersistencePort refreshTokenPersistencePort;
    private final TokenPolicy tokenPolicy;

    public IssueAuthTokensService(
            GenerateAccessTokenUseCase generateAccessTokenUseCase,
            GenerateRefreshTokenUseCase generateRefreshTokenUseCase,
            HashRefreshTokenUseCase hashRefreshTokenUseCase,
            RefreshTokenPersistencePort refreshTokenPersistencePort,
            TokenPolicy tokenPolicy
    ) {
        this.tokenPolicy = tokenPolicy;
        this.generateAccessTokenUseCase = generateAccessTokenUseCase;
        this.generateRefreshTokenUseCase = generateRefreshTokenUseCase;
        this.hashRefreshTokenUseCase = hashRefreshTokenUseCase;
        this.refreshTokenPersistencePort = refreshTokenPersistencePort;
    }

    @Override
    public AuthResponse execute(UserDomain user, String ip, String device) {
        String refreshToken = generateRefreshTokenUseCase.execute();

        // O publicId nasce no create(): é o id da sessão que vai na claim sid do access token
        RefreshTokenDomain session = RefreshTokenDomain.create(
                user.id(),
                hashRefreshTokenUseCase.execute(refreshToken),
                ip,
                device,
                tokenPolicy.sessionTtl()
        );
        refreshTokenPersistencePort.save(session);

        String accessToken = generateAccessTokenUseCase.execute(user.id(), user.role().name(), session.publicId());

        return new AuthResponse(accessToken, refreshToken);
    }
}
