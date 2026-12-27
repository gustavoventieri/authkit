package com.auth.api.framework.support;

import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.shared.enumerated.MfaStatus;
import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringRoleDataRepository;
import com.auth.api.framework.user.adapter.port.out.persistence.SpringUserDataRepository;
import com.auth.api.framework.user.adapter.port.out.persistence.UserEntity;

import java.time.LocalDateTime;
import java.util.UUID;

/** Cria usuários direto no banco para testes de persistência. */
public final class TestUsers {

    private TestUsers() {
    }

    public static String create(SpringUserDataRepository users, SpringRoleDataRepository roles, String roleName) {
        LocalDateTime now = LocalDateTime.now();
        String id = UUID.randomUUID().toString();
        users.save(UserEntity.builder()
                .id(id)
                .name("Jane Doe")
                .email(id + "@example.com")
                .password("hashed")
                .role(roles.findByName(roleName).orElseThrow())
                .verified(true)
                .active(true)
                .mfaStatus(MfaStatus.ENABLED)
                .createdAt(now)
                .updatedAt(now)
                .build());
        return id;
    }

    public static String create(SpringUserDataRepository users, SpringRoleDataRepository roles) {
        return create(users, roles, RoleDomain.USER);
    }
}
