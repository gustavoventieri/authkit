package com.auth.api.core.access.application.port.in.role;

import com.auth.api.core.access.domain.RoleDomain;

public interface UpdateRoleUseCase {
    RoleDomain execute(String adminUserId, Long roleId, String name);
}
