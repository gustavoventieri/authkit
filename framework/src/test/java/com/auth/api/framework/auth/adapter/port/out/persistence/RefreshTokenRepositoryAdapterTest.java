package com.auth.api.framework.auth.adapter.port.out.persistence;

import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.domain.RefreshTokenDomain;
import com.auth.api.core.shared.enumerated.MfaStatus;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringRoleDataRepository;
import com.auth.api.framework.support.TestcontainersConfiguration;
import com.auth.api.framework.user.adapter.port.out.persistence.SpringUserDataRepository;
import com.auth.api.framework.user.adapter.port.out.persistence.UserEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "BLACK_LIST_ENABLED=false")
@Import(TestcontainersConfiguration.class)
class RefreshTokenRepositoryAdapterTest {

    @Autowired
    RefreshTokenPersistencePort refreshTokens;

    @Autowired
    SpringUserDataRepository users;

    @Autowired
    SpringRoleDataRepository roles;

    @Test
    void activeSessionsExcludeRevokedAndExpiredOnesNewestFirst() {
        String userId = createUser();
        LocalDateTime now = LocalDateTime.now();

        RefreshTokenDomain older = session(userId, now.minusDays(2));
        RefreshTokenDomain newer = session(userId, now.minusHours(1));
        RefreshTokenDomain revoked = session(userId, now.minusHours(2)).revoke();
        RefreshTokenDomain expired = session(userId, now.minusDays(40)).toBuilder()
                .expiresAt(now.minusDays(10))
                .build();
        RefreshTokenDomain otherUser = session(createUser(), now);

        List.of(older, newer, revoked, expired, otherUser).forEach(refreshTokens::save);

        List<String> active = refreshTokens.findActiveByUserId(userId).stream()
                .map(RefreshTokenDomain::publicId)
                .toList();

        assertEquals(List.of(newer.publicId(), older.publicId()), active);
    }

    private RefreshTokenDomain session(String userId, LocalDateTime createdAt) {
        return RefreshTokenDomain.create(userId, UUID.randomUUID().toString(), "127.0.0.1", "test", Duration.ofDays(30))
                .toBuilder()
                .createdAt(createdAt)
                .build();
    }

    private String createUser() {
        LocalDateTime now = LocalDateTime.now();
        String id = UUID.randomUUID().toString();
        users.save(UserEntity.builder()
                .id(id)
                .name("Jane Doe")
                .email(id + "@example.com")
                .password("hashed")
                .role(roles.findByName(RoleDomain.USER).orElseThrow())
                .verified(true)
                .active(true)
                .mfaStatus(MfaStatus.ENABLED)
                .createdAt(now)
                .updatedAt(now)
                .build());
        return id;
    }
}
