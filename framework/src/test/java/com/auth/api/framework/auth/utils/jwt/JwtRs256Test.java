package com.auth.api.framework.auth.utils.jwt;

import com.auth.api.core.auth.domain.AccessTokenClaims;
import com.auth.api.framework.auth.adapter.port.in.web.JwksController;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtRs256Test {

    private final JwtProperties props = new JwtProperties(null, null, null, "test-issuer", Duration.ofMinutes(5));
    private final JwtKeyProvider keys = new JwtKeyProvider(props);

    @Test
    void tokenSignedWithPrivateKeyIsValidatedByApiAndByConsumerUsingOnlyJwks() throws Exception {
        String token = new JwtAccessTokenGenerator(props, keys).execute("user-1", "USER", List.of("arts", "financial"), "session-1", false);

        AccessTokenClaims claims = new JwtAccessTokenVerifier(props, keys).execute(token).orElseThrow();
        assertEquals("user-1", claims.userId());
        assertEquals("USER", claims.role());
        assertEquals(List.of("arts", "financial"), claims.permissions());
        assertEquals("session-1", claims.sessionId());
        assertNotNull(claims.issuedAt());
        assertFalse(claims.passwordChangeRequired());

        // Consumidor externo: só conhece o JWKS publicado.
        @SuppressWarnings("unchecked")
        Map<String, Object> jwk = ((List<Map<String, Object>>) new JwksController(keys).jwks().getBody().get("keys")).get(0);
        assertEquals(JWT.decode(token).getKeyId(), jwk.get("kid"));

        RSAPublicKey pub = (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new RSAPublicKeySpec(
                new BigInteger(1, Base64.getUrlDecoder().decode((String) jwk.get("n"))),
                new BigInteger(1, Base64.getUrlDecoder().decode((String) jwk.get("e")))));
        assertDoesNotThrow(() -> JWT.require(Algorithm.RSA256(pub, null)).withIssuer("test-issuer").build().verify(token));
    }

    @Test
    void temporaryPasswordTravelsInThePwdChangeClaim() {
        String token = new JwtAccessTokenGenerator(props, keys).execute("user-1", "USER", List.of(), "session-1", true);

        assertTrue(new JwtAccessTokenVerifier(props, keys).execute(token).orElseThrow().passwordChangeRequired());
    }

    @Test
    void tokenFromAnotherKeyIsRejected() {
        JwtKeyProvider other = new JwtKeyProvider(props);
        String forged = new JwtAccessTokenGenerator(props, other).execute("user-1", "USER", List.of(), "session-1", false);
        assertTrue(new JwtAccessTokenVerifier(props, keys).execute(forged).isEmpty());
    }

    @Test
    void tokenWithoutSessionIdIsRejected() {
        // Assinatura válida, mas sem sid não há como checar a blacklist
        String withoutSid = JWT.create()
                .withIssuer("test-issuer")
                .withSubject("user-1")
                .withClaim("role", "USER")
                .withClaim("permissions", List.<String>of())
                .withIssuedAt(java.time.Instant.now())
                .withExpiresAt(java.time.Instant.now().plusSeconds(60))
                .sign(Algorithm.RSA256(keys.publicKey(), keys.privateKey()));

        assertTrue(new JwtAccessTokenVerifier(props, keys).execute(withoutSid).isEmpty());
    }

    @Test
    void tokenWithoutPermissionsClaimIsRejected() {
        String withoutPermissions = JWT.create()
                .withIssuer("test-issuer")
                .withSubject("user-1")
                .withClaim("role", "USER")
                .withClaim("sid", "session-1")
                .withIssuedAt(java.time.Instant.now())
                .withExpiresAt(java.time.Instant.now().plusSeconds(60))
                .sign(Algorithm.RSA256(keys.publicKey(), keys.privateKey()));

        assertTrue(new JwtAccessTokenVerifier(props, keys).execute(withoutPermissions).isEmpty());
    }

    @Test
    void pemConfiguredKeysRoundTrip() {
        String privPem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(keys.privateKey().getEncoded())
                + "\n-----END PRIVATE KEY-----";
        JwtKeyProvider loaded = new JwtKeyProvider(new JwtProperties(privPem.replace("\n", "\\n"), null, "k1", "test-issuer", Duration.ofMinutes(5)));
        assertEquals(keys.publicKey(), loaded.publicKey());
        assertEquals("k1", loaded.keyId());
        assertTrue(loaded.publicKeyPem().startsWith("-----BEGIN PUBLIC KEY-----"));
    }
}
