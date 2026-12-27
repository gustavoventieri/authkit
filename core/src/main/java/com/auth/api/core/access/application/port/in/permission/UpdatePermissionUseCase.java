package com.auth.api.core.access.application.port.in.permission;

import com.auth.api.core.access.domain.PermissionDomain;

public interface UpdatePermissionUseCase {
    PermissionDomain execute(String adminUserId, Long permissionId, String name);
}
