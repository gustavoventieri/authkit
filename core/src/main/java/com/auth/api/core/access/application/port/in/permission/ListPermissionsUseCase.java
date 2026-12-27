package com.auth.api.core.access.application.port.in.permission;

import com.auth.api.core.access.domain.PermissionDomain;

import java.util.List;

public interface ListPermissionsUseCase {
    List<PermissionDomain> execute();
}
