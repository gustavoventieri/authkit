package com.auth.api.core.auth.application.service.accessToken;

import com.auth.api.core.auth.application.port.in.accessToken.AuthenticateAccessTokenUseCase;
import com.auth.api.core.auth.application.port.in.accessToken.VerifyAccessTokenUseCase;
import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.domain.AccessTokenClaims;

import java.util.Optional;

public class AuthenticateAccessTokenService implements AuthenticateAccessTokenUseCase {

    private final VerifyAccessTokenUseCase verifyAccessTokenUseCase;
    private final AccessTokenBlacklistPort accessTokenBlacklistPort;

    public AuthenticateAccessTokenService(
            VerifyAccessTokenUseCase verifyAccessTokenUseCase,
            AccessTokenBlacklistPort accessTokenBlacklistPort
    ) {
        this.verifyAccessTokenUseCase = verifyAccessTokenUseCase;
        this.accessTokenBlacklistPort = accessTokenBlacklistPort;
    }

    @Override
    public Optional<AccessTokenClaims> execute(String token) {
        // A blacklist só é consultada para tokens com assinatura válida: lixo não chega no Redis
        return verifyAccessTokenUseCase.execute(token)
                .filter(claims -> !accessTokenBlacklistPort.isRevoked(
                        claims.sessionId(),
                        claims.userId(),
                        claims.issuedAt()
                ));
    }
}
