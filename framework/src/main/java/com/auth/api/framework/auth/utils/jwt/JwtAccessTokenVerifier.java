package com.auth.api.framework.auth.utils.jwt;

import com.auth.api.core.auth.application.port.in.accessToken.VerifyAccessTokenUseCase;
import com.auth.api.core.auth.domain.AccessTokenClaims;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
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
                .withClaimPresence("permissions")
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

        String role = jwt.getClaim("role").asString();
        List<String> permissions = jwt.getClaim("permissions").asList(String.class);
        String sessionId = jwt.getClaim("sid").asString();
        Instant issuedAt = jwt.getIssuedAtAsInstant();

        if (isBlank(role) || permissions == null || isBlank(jwt.getSubject()) || isBlank(sessionId) || issuedAt == null) {
            return Optional.empty();
        }

        // Tokens emitidos antes dessa claim existir não a têm: valem como senha já trocada
        boolean passwordChangeRequired = Boolean.TRUE.equals(jwt.getClaim("pwd_change").asBoolean());
        return Optional.of(new AccessTokenClaims(
                jwt.getSubject(), role, List.copyOf(permissions), sessionId, issuedAt, passwordChangeRequired));
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
