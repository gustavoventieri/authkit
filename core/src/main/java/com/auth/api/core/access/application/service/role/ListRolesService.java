package com.auth.api.core.access.application.service.role;

import com.auth.api.core.access.application.port.in.role.ListRolesUseCase;
import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.access.domain.RoleDomain;

import java.util.List;

public class ListRolesService implements ListRolesUseCase {

    private final RolePersistencePort rolePersistencePort;

    public ListRolesService(RolePersistencePort rolePersistencePort) {
        this.rolePersistencePort = rolePersistencePort;
    }

    @Override
    public List<RoleDomain> execute() {
        return rolePersistencePort.findAll();
    }
}
