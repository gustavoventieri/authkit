package com.auth.api.core.auth.domain;

import java.time.LocalDateTime;

public interface OneTimeToken extends ExpirableToken {

    String otpCode();

    LocalDateTime usedAt();

    default boolean isUsed() {
        return usedAt() != null;
    }

    default boolean isUsable() {
        return !isUsed() && !isExpired();
    }
}
