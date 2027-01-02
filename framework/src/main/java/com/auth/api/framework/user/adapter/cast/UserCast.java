package com.auth.api.framework.user.adapter.cast;

import com.auth.api.framework.access.adapter.port.out.persistence.entity.RoleEntity;
import com.auth.api.framework.access.adapter.cast.RoleCast;
import com.auth.api.core.shared.enumerated.MfaStatus;
import com.auth.api.core.user.domain.UserDomain;
import com.auth.api.framework.user.adapter.port.out.persistence.UserEntity;

public class UserCast {

    public static UserEntity toEntity(UserDomain userDomain, RoleEntity role) {
        return UserEntity.builder()
                .id(userDomain.id())
                .name(userDomain.name())
                .email(userDomain.email())
                .password(userDomain.password())
                .role(role)
                .verified(userDomain.isVerified())
                .active(userDomain.isActive())
                .mfaStatus(userDomain.mfaStatus() != null ? userDomain.mfaStatus() : MfaStatus.PENDING)
                .createdAt(userDomain.createdAt())
                .updatedAt(userDomain.updatedAt())
                .version(userDomain.version())
                .mustChangePassword(userDomain.mustChangePassword())
                .build();
    }

    public static UserDomain toDomain(UserEntity entity) {
        return new UserDomain(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getPassword(),
                RoleCast.toDomain(entity.getRole()),
                entity.isVerified(),
                entity.isActive(),
                entity.getMfaStatus() != null ? entity.getMfaStatus() : MfaStatus.PENDING,
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getVersion(),
                entity.isMustChangePassword()
        );
    }
}