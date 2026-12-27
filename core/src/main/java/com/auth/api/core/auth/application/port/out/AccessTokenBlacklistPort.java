package com.auth.api.core.auth.application.port.out;

import java.time.Instant;

/**
 * Blacklist de access tokens revogados antes de expirarem.
 *
 * <p>A revogação é feita pela sessão (claim {@code sid} do access token), não pelo token em si:
 * quem revoga uma sessão de outro dispositivo só conhece o id dela, nunca o access token.
 *
 * <p>Implementações devem falhar fechado: se não for possível consultar ou gravar a blacklist,
 * lançam {@link com.auth.api.core.shared.exception.ServiceUnavailableException} em vez de
 * deixar o token passar.
 */
public interface AccessTokenBlacklistPort {

    /** Invalida todos os access tokens emitidos para a sessão. */
    void revokeSession(String sessionId);

    /** Invalida todos os access tokens do usuário emitidos até agora, de qualquer sessão. */
    void revokeAllForUser(String userId);

    /**
     * @param sessionId claim {@code sid} do access token
     * @param userId    claim {@code sub} do access token
     * @param issuedAt  claim {@code iat} do access token
     * @return true se a sessão foi revogada ou se o token foi emitido antes de uma revogação do usuário
     */
    boolean isRevoked(String sessionId, String userId, Instant issuedAt);
}
