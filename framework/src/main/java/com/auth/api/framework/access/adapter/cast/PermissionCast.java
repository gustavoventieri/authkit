package com.auth.api.framework.access.adapter.cast;

import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.framework.access.adapter.port.out.persistence.entity.PermissionEntity;

public final class PermissionCast {

    private PermissionCast() {
    }

    public static PermissionDomain toDomain(PermissionEntity entity) {
        return new PermissionDomain(entity.getId(), entity.getName());
    }

    public static PermissionEntity toEntity(PermissionDomain domain) {
        return PermissionEntity.builder()
                .id(domain.id())
                .name(domain.name())
                .build();
    }
}
