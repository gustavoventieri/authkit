package com.auth.api.core.access.application.service.role;

import com.auth.api.core.access.application.port.in.role.CreateRoleUseCase;
import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.shared.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CreateRoleService implements CreateRoleUseCase {

    private final RolePersistencePort rolePersistencePort;

    public CreateRoleService(RolePersistencePort rolePersistencePort) {
        this.rolePersistencePort = rolePersistencePort;
    }

    @Override
    public RoleDomain execute(String adminUserId, String name) {
        RoleDomain role = RoleDomain.create(name);

        if (rolePersistencePort.existsByName(role.name())) {
            throw new BusinessException("Role already exists");
        }

        RoleDomain saved = rolePersistencePort.save(role);
        log.warn("AUDIT role_created admin={} role={}", adminUserId, saved.name());
        return saved;
    }
}
