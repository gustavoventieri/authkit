package com.auth.api.framework.access.adapter.dto.response;

import com.auth.api.core.access.domain.RoleDomain;

/** @param system true para ADMIN e USER, que não podem ser renomeadas nem apagadas. */
public record RoleResponseDTO(
        Long id,
        String name,
        boolean system
) {

    public static RoleResponseDTO from(RoleDomain role) {
        return new RoleResponseDTO(role.id(), role.name(), role.isSystemRole());
    }
}
