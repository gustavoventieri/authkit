package com.auth.api.core.access.application.service.permission;

import com.auth.api.core.access.application.port.in.permission.DeletePermissionUseCase;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.shared.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeletePermissionService implements DeletePermissionUseCase {

    private final PermissionPersistencePort permissionPersistencePort;

    public DeletePermissionService(PermissionPersistencePort permissionPersistencePort) {
        this.permissionPersistencePort = permissionPersistencePort;
    }

    @Override
    public void execute(String adminUserId, Long permissionId) {
        PermissionDomain permission = permissionPersistencePort.findById(permissionId)
                .orElseThrow(() -> new NotFoundException("Permission not found"));

        permissionPersistencePort.deleteById(permissionId);
        log.warn("AUDIT permission_deleted admin={} permission={}", adminUserId, permission.name());
    }
}
