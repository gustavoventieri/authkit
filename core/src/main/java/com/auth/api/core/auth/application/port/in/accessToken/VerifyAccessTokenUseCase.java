package com.auth.api.core.auth.application.port.in.accessToken;

import com.auth.api.core.auth.domain.AccessTokenClaims;

import java.util.Optional;

public interface VerifyAccessTokenUseCase {

    /**
     * Verifica o access token uma única vez e devolve todas as claims.
     *
     * @return vazio se o token for nulo, inválido, expirado ou não tiver alguma das claims
     * obrigatórias ({@code sub}, {@code role}, {@code sid}, {@code iat})
     */
    Optional<AccessTokenClaims> execute(String token);
}
