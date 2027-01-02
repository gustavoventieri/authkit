package com.auth.api.core.auth.application.service.sign;

import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.auth.domain.TokenPolicy;
import com.auth.api.core.auth.application.dto.response.AuthResponse;
import com.auth.api.core.auth.application.port.in.accessToken.GenerateAccessTokenUseCase;
import com.auth.api.core.auth.application.port.in.refreshToken.GenerateRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.in.refreshToken.HashRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.in.sign.IssueAuthTokensUseCase;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.domain.RefreshTokenDomain;
import com.auth.api.core.user.domain.UserDomain;

import java.util.List;

public class IssueAuthTokensService implements IssueAuthTokensUseCase {

    private final GenerateAccessTokenUseCase generateAccessTokenUseCase;
    private final GenerateRefreshTokenUseCase generateRefreshTokenUseCase;
    private final HashRefreshTokenUseCase hashRefreshTokenUseCase;
    private final RefreshTokenPersistencePort refreshTokenPersistencePort;
    private final TokenPolicy tokenPolicy;
    private final PermissionPersistencePort permissionPersistencePort;

    public IssueAuthTokensService(
            GenerateAccessTokenUseCase generateAccessTokenUseCase,
            GenerateRefreshTokenUseCase generateRefreshTokenUseCase,
            HashRefreshTokenUseCase hashRefreshTokenUseCase,
            RefreshTokenPersistencePort refreshTokenPersistencePort,
            TokenPolicy tokenPolicy,
            PermissionPersistencePort permissionPersistencePort
    ) {
        this.tokenPolicy = tokenPolicy;
        this.generateAccessTokenUseCase = generateAccessTokenUseCase;
        this.generateRefreshTokenUseCase = generateRefreshTokenUseCase;
        this.hashRefreshTokenUseCase = hashRefreshTokenUseCase;
        this.refreshTokenPersistencePort = refreshTokenPersistencePort;
        this.permissionPersistencePort = permissionPersistencePort;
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

        String accessToken = generateAccessTokenUseCase.execute(user.id(), user.role().name(),
                permissionNames(user.id()), session.publicId(), user.mustChangePassword());

        return new AuthResponse(accessToken, refreshToken);
    }

    private List<String> permissionNames(String userId) {
        return permissionPersistencePort.findByUserId(userId).stream()
                .map(PermissionDomain::name)
                .toList();
    }
}
