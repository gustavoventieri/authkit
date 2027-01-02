package com.auth.api.framework.user.adapter.dto.response;

import com.auth.api.core.user.domain.UserDomain;

import java.time.LocalDateTime;

/** Usuário na listagem do admin: sem senha nem segredos. As permissions ficam em /admin/users/{id}/permissions. */
public record AdminUserResponseDTO(
        String id,
        String name,
        String email,
        String role,
        boolean verified,
        boolean active,
        String mfaStatus,
        boolean mustChangePassword,
        LocalDateTime createdAt
) {

    public static AdminUserResponseDTO from(UserDomain user) {
        return new AdminUserResponseDTO(
                user.id(),
                user.name(),
                user.email(),
                user.role().name(),
                user.isVerified(),
                user.isActive(),
                user.mfaStatus().name(),
                user.mustChangePassword(),
                user.createdAt()
        );
    }
}
