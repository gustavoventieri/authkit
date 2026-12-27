package com.auth.api.core.access.application.port.in.role;

import com.auth.api.core.access.domain.RoleDomain;

public interface CreateRoleUseCase {
    RoleDomain execute(String adminUserId, String name);
}
