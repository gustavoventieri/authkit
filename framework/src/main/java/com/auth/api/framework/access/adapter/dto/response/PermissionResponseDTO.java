package com.auth.api.framework.access.adapter.dto.response;

import com.auth.api.core.access.domain.PermissionDomain;

public record PermissionResponseDTO(
        Long id,
        String name
) {

    public static PermissionResponseDTO from(PermissionDomain permission) {
        return new PermissionResponseDTO(permission.id(), permission.name());
    }
}
