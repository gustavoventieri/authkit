package com.auth.api.core.auth.application.port.in.accessToken;

import com.auth.api.core.auth.domain.AccessTokenClaims;

import java.util.Optional;

public interface AuthenticateAccessTokenUseCase {

    /**
     * Verifica o access token e confere se ele não foi revogado.
     *
     * @return as claims se o token for válido e não revogado; vazio caso contrário
     * @throws com.auth.api.core.shared.exception.ServiceUnavailableException se a blacklist
     *         não puder ser consultada (fail-closed)
     */
    Optional<AccessTokenClaims> execute(String token);
}
