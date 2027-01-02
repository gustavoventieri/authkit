package com.auth.api.core.auth.domain;

import java.time.Instant;
import java.util.List;

/**
 * Claims de um access token já verificado (assinatura, issuer e expiração).
 *
 * @param userId    claim {@code sub}
 * @param role        claim {@code role}: nome da role do usuário
 * @param permissions claim {@code permissions}: nomes das permissions do usuário
 * @param sessionId claim {@code sid}: publicId do refresh token da sessão
 * @param issuedAt  claim {@code iat}
 * @param passwordChangeRequired claim {@code pwd_change}: a senha é temporária e precisa ser trocada;
 *                               enquanto isso, o token só vale para ver o próprio usuário e trocar a senha
 */
public record AccessTokenClaims(
        String userId,
        String role,
        List<String> permissions,
        String sessionId,
        Instant issuedAt,
        boolean passwordChangeRequired
) {
}
