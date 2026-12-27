package com.auth.api.framework.access.adapter.cast;

import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.framework.access.adapter.port.out.persistence.entity.RoleEntity;

public final class RoleCast {

    private RoleCast() {
    }

    public static RoleDomain toDomain(RoleEntity entity) {
        return new RoleDomain(entity.getId(), entity.getName());
    }

    public static RoleEntity toEntity(RoleDomain domain) {
        return RoleEntity.builder()
                .id(domain.id())
                .name(domain.name())
                .build();
    }
}
