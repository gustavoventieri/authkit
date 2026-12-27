package com.auth.api.core.access.application.service.permission;

import com.auth.api.core.access.application.port.in.permission.CreatePermissionUseCase;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.shared.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CreatePermissionService implements CreatePermissionUseCase {

    private final PermissionPersistencePort permissionPersistencePort;

    public CreatePermissionService(PermissionPersistencePort permissionPersistencePort) {
        this.permissionPersistencePort = permissionPersistencePort;
    }

    @Override
    public PermissionDomain execute(String adminUserId, String name) {
        PermissionDomain permission = PermissionDomain.create(name);

        if (permissionPersistencePort.existsByName(permission.name())) {
            throw new BusinessException("Permission already exists");
        }

        PermissionDomain saved = permissionPersistencePort.save(permission);
        log.warn("AUDIT permission_created admin={} permission={}", adminUserId, saved.name());
        return saved;
    }
}
