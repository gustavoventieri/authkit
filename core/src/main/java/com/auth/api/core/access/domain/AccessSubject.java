package com.auth.api.core.access.domain;

import java.util.Set;

/**
 * Quem está pedindo acesso, com os atributos usados pela {@link LinkAccessPolicy}.
 *
 * @param role        nome da role do usuário
 * @param permissions nomes das permissions do usuário
 */
public record AccessSubject(
        String userId,
        String role,
        Set<String> permissions
) {

    public AccessSubject {
        permissions = permissions == null ? Set.of() : Set.copyOf(permissions);
    }

    public boolean isAdmin() {
        return RoleDomain.ADMIN.equals(role);
    }
}
