package com.auth.api.core.support;

import com.auth.api.core.auth.domain.RefreshTokenDomain;
import com.auth.api.core.shared.enumerated.MfaStatus;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.shared.transaction.TransactionManager;
import com.auth.api.core.user.domain.UserDomain;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.function.Supplier;

public final class TestFixtures {

    public static final String USER_ID = "user-1";
    public static final String SESSION_ID = "session-1";

    private TestFixtures() {
    }

    public static UserDomain activeUser() {
        LocalDateTime now = LocalDateTime.now();
        return UserDomain.builder()
                .id(USER_ID)
                .name("Jane Doe")
                .email("jane@example.com")
                .password("hashed")
                .role(new RoleDomain(2L, RoleDomain.USER))
                .isVerified(true)
                .isActive(true)
                .mfaStatus(MfaStatus.ENABLED)
                .createdAt(now)
                .updatedAt(now)
                .version(0L)
                .build();
    }

    public static RefreshTokenDomain activeSession() {
        return RefreshTokenDomain.create(USER_ID, "hash", "127.0.0.1", "test-device", Duration.ofDays(30))
                .toBuilder()
                .id(1L)
                .publicId(SESSION_ID)
                .build();
    }

    /** Executa a ação direto, sem transação real; suficiente para checar ordem e efeitos. */
    public static TransactionManager directTransactions() {
        return new TransactionManager() {
            @Override
            public <T> T execute(Supplier<T> action) {
                return action.get();
            }
        };
    }
}
