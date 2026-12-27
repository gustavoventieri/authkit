package com.auth.api.core.access.application.service.link;

import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.shared.exception.NotFoundException;

import java.util.LinkedHashSet;
import java.util.Set;

/** Normaliza os nomes de roles/permissions de um link e garante que todos existem. */
public class LinkTargetsResolver {

    private final RolePersistencePort rolePersistencePort;
    private final PermissionPersistencePort permissionPersistencePort;

    public LinkTargetsResolver(
            RolePersistencePort rolePersistencePort,
            PermissionPersistencePort permissionPersistencePort
    ) {
        this.rolePersistencePort = rolePersistencePort;
        this.permissionPersistencePort = permissionPersistencePort;
    }

    public Set<String> roles(Set<String> names) {
        Set<String> resolved = new LinkedHashSet<>();
        for (String name : names == null ? Set.<String>of() : names) {
            String normalized = RoleDomain.normalize(name);
            rolePersistencePort.findByName(normalized)
                    .orElseThrow(() -> new NotFoundException("Role not found: " + normalized));
            resolved.add(normalized);
        }
        return resolved;
    }

    public Set<String> permissions(Set<String> names) {
        Set<String> resolved = new LinkedHashSet<>();
        for (String name : names == null ? Set.<String>of() : names) {
            String normalized = PermissionDomain.normalize(name);
            permissionPersistencePort.findByName(normalized)
                    .orElseThrow(() -> new NotFoundException("Permission not found: " + normalized));
            resolved.add(normalized);
        }
        return resolved;
    }
}
