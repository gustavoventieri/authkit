package com.auth.api.core.access.application.service.role;

import com.auth.api.core.access.application.port.in.role.UpdateRoleUseCase;
import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.shared.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UpdateRoleService implements UpdateRoleUseCase {

    private final RolePersistencePort rolePersistencePort;

    public UpdateRoleService(RolePersistencePort rolePersistencePort) {
        this.rolePersistencePort = rolePersistencePort;
    }

    @Override
    public RoleDomain execute(String adminUserId, Long roleId, String name) {
        RoleDomain current = rolePersistencePort.findById(roleId)
                .orElseThrow(() -> new NotFoundException("Role not found"));
        RoleDomain renamed = current.rename(name);

        if (!renamed.name().equals(current.name()) && rolePersistencePort.existsByName(renamed.name())) {
            throw new BusinessException("Role already exists");
        }

        RoleDomain saved = rolePersistencePort.save(renamed);
        log.warn("AUDIT role_renamed admin={} from={} to={}", adminUserId, current.name(), saved.name());
        return saved;
    }
}
