package com.auth.api.core.auth.domain;

import java.time.Instant;

/**
 * Claims de um access token já verificado (assinatura, issuer e expiração).
 *
 * @param userId    claim {@code sub}
 * @param role      claim {@code role}: nome da role do usuário
 * @param sessionId claim {@code sid}: publicId do refresh token da sessão
 * @param issuedAt  claim {@code iat}
 */
public record AccessTokenClaims(
        String userId,
        String role,
        String sessionId,
        Instant issuedAt
) {
}
