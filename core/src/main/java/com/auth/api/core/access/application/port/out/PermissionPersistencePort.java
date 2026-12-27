package com.auth.api.core.access.application.port.out;

import com.auth.api.core.access.domain.PermissionDomain;

import java.util.List;
import java.util.Optional;

public interface PermissionPersistencePort {

    Optional<PermissionDomain> findById(Long id);

    Optional<PermissionDomain> findByName(String name);

    List<PermissionDomain> findAll();

    boolean existsByName(String name);

    PermissionDomain save(PermissionDomain permission);

    /** Remove a permission e, em cascata, as atribuições a usuários e links. */
    void deleteById(Long id);

    /** Permissions concedidas ao usuário, em ordem alfabética. */
    List<PermissionDomain> findByUserId(String userId);

    /** Idempotente: conceder de novo uma permission que o usuário já tem não faz nada. */
    void grantToUser(String userId, Long permissionId);

    void revokeFromUser(String userId, Long permissionId);
}
