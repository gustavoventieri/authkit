package com.auth.api.core.access.application.service.permission;

import com.auth.api.core.access.application.port.in.permission.UpdatePermissionUseCase;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.shared.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;

/**
 * Renomeia a permission. Atenção: o nome vai no access token, então sites que checam o nome antigo
 * deixam de reconhecê-la a partir da próxima renovação dos tokens.
 */
@Slf4j
public class UpdatePermissionService implements UpdatePermissionUseCase {

    private final PermissionPersistencePort permissionPersistencePort;

    public UpdatePermissionService(PermissionPersistencePort permissionPersistencePort) {
        this.permissionPersistencePort = permissionPersistencePort;
    }

    @Override
    public PermissionDomain execute(String adminUserId, Long permissionId, String name) {
        PermissionDomain current = permissionPersistencePort.findById(permissionId)
                .orElseThrow(() -> new NotFoundException("Permission not found"));
        PermissionDomain renamed = current.rename(name);

        if (!renamed.name().equals(current.name()) && permissionPersistencePort.existsByName(renamed.name())) {
            throw new BusinessException("Permission already exists");
        }

        PermissionDomain saved = permissionPersistencePort.save(renamed);
        log.warn("AUDIT permission_renamed admin={} from={} to={}", adminUserId, current.name(), saved.name());
        return saved;
    }
}
