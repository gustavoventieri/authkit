package com.auth.api.framework.auth.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * @param sessionExpiration        duração da sessão / refresh token (SESSION_EXPIRATION_TIME)
 * @param mfaChallengeExpiration   validade do desafio MFA (MFA_CHALLENGE_EXPIRATION_TIME)
 * @param mfaChallengeMaxAttempts  códigos errados aceitos por desafio MFA (MFA_CHALLENGE_MAX_ATTEMPTS)
 * @param emailCodeExpiration      validade dos códigos enviados por e-mail (EMAIL_CODE_EXPIRATION_TIME)
 * @param emailCodeResendInterval  intervalo mínimo entre reenvios do código (EMAIL_CODE_RESEND_INTERVAL)
 */
@ConfigurationProperties(prefix = "app.security.tokens")
public record TokenProperties(
        Duration sessionExpiration,
        Duration mfaChallengeExpiration,
        int mfaChallengeMaxAttempts,
        Duration emailCodeExpiration,
        Duration emailCodeResendInterval
) {
}
