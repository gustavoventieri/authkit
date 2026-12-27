package com.auth.api.core.auth.domain;

import java.time.Duration;
import java.util.Objects;

/**
 * Tempos de vida e limites dos tokens emitidos pelo core. Os valores vêm da configuração
 * (framework); o core só os recebe, sem depender de Spring.
 *
 * @param sessionTtl              duração da sessão / refresh token
 * @param mfaChallengeTtl         validade do desafio MFA emitido após a senha
 * @param mfaChallengeMaxAttempts códigos errados aceitos antes de invalidar o desafio
 * @param emailCodeTtl            validade dos códigos enviados por e-mail (verificação e reset de senha)
 */
public record TokenPolicy(
        Duration sessionTtl,
        Duration mfaChallengeTtl,
        int mfaChallengeMaxAttempts,
        Duration emailCodeTtl
) {
    public TokenPolicy {
        requirePositive(sessionTtl, "sessionTtl");
        requirePositive(mfaChallengeTtl, "mfaChallengeTtl");
        requirePositive(emailCodeTtl, "emailCodeTtl");
        if (mfaChallengeMaxAttempts < 1) {
            throw new IllegalArgumentException("mfaChallengeMaxAttempts must be at least 1");
        }
    }

    private static void requirePositive(Duration value, String name) {
        Objects.requireNonNull(value, name + " is required");
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(name + " must be positive");
        }
    }
}
