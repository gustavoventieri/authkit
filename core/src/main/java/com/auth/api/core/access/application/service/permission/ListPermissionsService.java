package com.auth.api.core.access.application.service.permission;

import com.auth.api.core.access.application.port.in.permission.ListPermissionsUseCase;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;

import java.util.List;

public class ListPermissionsService implements ListPermissionsUseCase {

    private final PermissionPersistencePort permissionPersistencePort;

    public ListPermissionsService(PermissionPersistencePort permissionPersistencePort) {
        this.permissionPersistencePort = permissionPersistencePort;
    }

    @Override
    public List<PermissionDomain> execute() {
        return permissionPersistencePort.findAll();
    }
}
