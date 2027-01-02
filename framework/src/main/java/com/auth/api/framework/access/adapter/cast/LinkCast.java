package com.auth.api.framework.access.adapter.cast;

import com.auth.api.core.access.domain.LinkDomain;
import com.auth.api.framework.access.adapter.port.out.persistence.entity.LinkEntity;
import com.auth.api.framework.access.adapter.port.out.persistence.entity.PermissionEntity;
import com.auth.api.framework.access.adapter.port.out.persistence.entity.RoleEntity;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

public final class LinkCast {

    private LinkCast() {
    }

    public static LinkDomain toDomain(LinkEntity entity) {
        return new LinkDomain(
                entity.getId(),
                entity.getName(),
                entity.getUrl(),
                entity.getDescription(),
                entity.getTag(),
                entity.isActive(),
                entity.getRoles().stream().map(RoleEntity::getName).collect(Collectors.toSet()),
                entity.getPermissions().stream().map(PermissionEntity::getName).collect(Collectors.toSet()),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static LinkEntity toEntity(LinkDomain domain, List<RoleEntity> roles, List<PermissionEntity> permissions) {
        return LinkEntity.builder()
                .id(domain.id())
                .name(domain.name())
                .url(domain.url())
                .description(domain.description())
                .tag(domain.tag())
                .active(domain.active())
                .roles(new HashSet<>(roles))
                .permissions(new HashSet<>(permissions))
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .build();
    }
}
