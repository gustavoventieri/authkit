package com.auth.api.core.access.application.port.in.permission;

import com.auth.api.core.access.domain.PermissionDomain;

public interface CreatePermissionUseCase {
    PermissionDomain execute(String adminUserId, String name);
}
