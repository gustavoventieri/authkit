package com.auth.api.core.auth.domain;

import lombok.Builder;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Desafio MFA criado após a senha ser validada. O token bruto vai para o cliente
 * e apenas o hash fica persistido. É de uso único, expira rápido e aceita
 * um número limitado de códigos errados.
 */
@Builder(toBuilder = true)
public record MfaChallengeDomain(
        String id,
        String userId,
        String tokenHash,
        MfaChallengePurpose purpose,
        int failedAttempts,
        LocalDateTime expiresAt,
        LocalDateTime createdAt,
        LocalDateTime usedAt,
        /**
         * Hash do código enviado por e-mail quando o setup do TOTP veio do sign-in (só senha).
         * null = não exige confirmação de e-mail (ex.: desafio emitido pelo verify-email).
         */
        String emailCodeHash,
        LocalDateTime emailConfirmedAt,
        /** Versão para lock otimista (null = ainda não persistido). */
        Long version
) implements ExpirableToken {

    public static MfaChallengeDomain create(String userId, String tokenHash, MfaChallengePurpose purpose, Duration ttl) {
        LocalDateTime now = LocalDateTime.now();

        return MfaChallengeDomain.builder()
                .id(UUID.randomUUID().toString())
                .userId(userId)
                .tokenHash(tokenHash)
                .purpose(purpose)
                .failedAttempts(0)
                .createdAt(now)
                .expiresAt(now.plus(ttl))
                .build();
    }

    /** Exige o código do e-mail antes de liberar o setup do TOTP. */
    public MfaChallengeDomain withEmailCode(String emailCodeHash) {
        return this.toBuilder()
                .emailCodeHash(emailCodeHash)
                .build();
    }

    /** true enquanto o setup estiver bloqueado aguardando o código do e-mail. */
    public boolean requiresEmailCode() {
        return emailCodeHash != null && emailConfirmedAt == null;
    }

    public MfaChallengeDomain confirmEmail() {
        return this.toBuilder()
                .emailConfirmedAt(LocalDateTime.now())
                .build();
    }

    public boolean isUsed() {
        return usedAt != null;
    }

    public boolean hasAttemptsLeft(int maxFailedAttempts) {
        return failedAttempts < maxFailedAttempts;
    }

    public boolean isUsable(int maxFailedAttempts) {
        return !isUsed() && !isExpired() && hasAttemptsLeft(maxFailedAttempts);
    }

    public MfaChallengeDomain registerFailedAttempt() {
        return this.toBuilder()
                .failedAttempts(failedAttempts + 1)
                .build();
    }

    public MfaChallengeDomain markAsUsed() {
        return this.toBuilder()
                .usedAt(LocalDateTime.now())
                .build();
    }
}
