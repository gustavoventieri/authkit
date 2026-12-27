package com.auth.api.framework.auth.utils.jwt;

import com.auth.api.core.auth.application.port.in.accessToken.VerifyAccessTokenUseCase;
import com.auth.api.core.auth.domain.AccessTokenClaims;
import com.auth.api.core.shared.enumerated.Roles;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;

@Component
public class JwtAccessTokenVerifier implements VerifyAccessTokenUseCase {

    private final JWTVerifier verifier;

    public JwtAccessTokenVerifier(JwtProperties properties, JwtKeyProvider keys) {
        this.verifier = JWT
                .require(Algorithm.RSA256(keys.publicKey(), null))
                .withIssuer(properties.issuer())
                // Sem essas claims o token não pode ser checado na blacklist: é rejeitado
                .withClaimPresence("sub")
                .withClaimPresence("role")
                .withClaimPresence("sid")
                .withClaimPresence("iat")
                .build();
    }

    @Override
    public Optional<AccessTokenClaims> execute(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        DecodedJWT jwt;
        try {
            jwt = verifier.verify(token);
        } catch (JWTVerificationException ex) {
            return Optional.empty();
        }

        Roles role = parseRole(jwt.getClaim("role").asString());
        String sessionId = jwt.getClaim("sid").asString();
        Instant issuedAt = jwt.getIssuedAtAsInstant();

        if (role == null || isBlank(jwt.getSubject()) || isBlank(sessionId) || issuedAt == null) {
            return Optional.empty();
        }

        return Optional.of(new AccessTokenClaims(jwt.getSubject(), role, sessionId, issuedAt));
    }

    private static Roles parseRole(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Roles.valueOf(value);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
