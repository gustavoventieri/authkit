package com.auth.api.core.access.application.service.permission;

import com.auth.api.core.access.application.port.in.permission.ListUserPermissionsUseCase;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;

import java.util.List;

public class ListUserPermissionsService implements ListUserPermissionsUseCase {

    private final PermissionPersistencePort permissionPersistencePort;
    private final UserAuthenticationPersistencePort userAuthenticationPersistencePort;

    public ListUserPermissionsService(
            PermissionPersistencePort permissionPersistencePort,
            UserAuthenticationPersistencePort userAuthenticationPersistencePort
    ) {
        this.permissionPersistencePort = permissionPersistencePort;
        this.userAuthenticationPersistencePort = userAuthenticationPersistencePort;
    }

    @Override
    public List<PermissionDomain> execute(String userId) {
        userAuthenticationPersistencePort.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return permissionPersistencePort.findByUserId(userId);
    }
}
