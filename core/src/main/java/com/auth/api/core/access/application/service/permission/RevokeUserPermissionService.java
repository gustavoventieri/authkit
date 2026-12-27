package com.auth.api.core.access.application.service.permission;

import com.auth.api.core.access.application.port.in.permission.RevokeUserPermissionUseCase;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RevokeUserPermissionService implements RevokeUserPermissionUseCase {

    private final PermissionPersistencePort permissionPersistencePort;
    private final UserAuthenticationPersistencePort userAuthenticationPersistencePort;

    public RevokeUserPermissionService(
            PermissionPersistencePort permissionPersistencePort,
            UserAuthenticationPersistencePort userAuthenticationPersistencePort
    ) {
        this.permissionPersistencePort = permissionPersistencePort;
        this.userAuthenticationPersistencePort = userAuthenticationPersistencePort;
    }

    @Override
    public void execute(String adminUserId, String userId, String permissionName) {
        PermissionDomain permission = permissionPersistencePort.findByName(PermissionDomain.normalize(permissionName))
                .orElseThrow(() -> new NotFoundException("Permission not found"));
        userAuthenticationPersistencePort.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        permissionPersistencePort.revokeFromUser(userId, permission.id());
        log.warn("AUDIT permission_revoked admin={} user={} permission={}", adminUserId, userId, permission.name());
    }
}
