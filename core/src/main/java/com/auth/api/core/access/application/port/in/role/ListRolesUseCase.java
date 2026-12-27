package com.auth.api.core.access.application.port.in.role;

import com.auth.api.core.access.domain.RoleDomain;

import java.util.List;

public interface ListRolesUseCase {
    List<RoleDomain> execute();
}
