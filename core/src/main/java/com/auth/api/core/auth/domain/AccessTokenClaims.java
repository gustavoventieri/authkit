package com.auth.api.core.auth.domain;

import com.auth.api.core.shared.enumerated.Roles;

import java.time.Instant;

/**
 * Claims de um access token já verificado (assinatura, issuer e expiração).
 *
 * @param userId    claim {@code sub}
 * @param role      claim {@code role}
 * @param sessionId claim {@code sid}: publicId do refresh token da sessão
 * @param issuedAt  claim {@code iat}
 */
public record AccessTokenClaims(
        String userId,
        Roles role,
        String sessionId,
        Instant issuedAt
) {
}
