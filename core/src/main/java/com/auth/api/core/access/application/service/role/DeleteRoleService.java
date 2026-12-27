package com.auth.api.core.access.application.service.role;

import com.auth.api.core.access.application.port.in.role.DeleteRoleUseCase;
import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.shared.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteRoleService implements DeleteRoleUseCase {

    private final RolePersistencePort rolePersistencePort;

    public DeleteRoleService(RolePersistencePort rolePersistencePort) {
        this.rolePersistencePort = rolePersistencePort;
    }

    @Override
    public void execute(String adminUserId, Long roleId) {
        RoleDomain role = rolePersistencePort.findById(roleId)
                .orElseThrow(() -> new NotFoundException("Role not found"));

        if (role.isSystemRole()) {
            throw new BusinessException("System roles cannot be deleted");
        }
        if (rolePersistencePort.isAssignedToAnyUser(roleId)) {
            throw new BusinessException("Role is assigned to users. Move them to another role first");
        }

        rolePersistencePort.deleteById(roleId);
        log.warn("AUDIT role_deleted admin={} role={}", adminUserId, role.name());
    }
}
