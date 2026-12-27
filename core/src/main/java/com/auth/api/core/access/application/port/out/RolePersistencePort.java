package com.auth.api.core.access.application.port.out;

import com.auth.api.core.access.domain.RoleDomain;

import java.util.List;
import java.util.Optional;

public interface RolePersistencePort {

    Optional<RoleDomain> findByName(String name);

    Optional<RoleDomain> findById(Long id);

    List<RoleDomain> findAll();

    boolean existsByName(String name);

    RoleDomain save(RoleDomain role);

    void deleteById(Long id);

    /** true se algum usuário tem essa role (ela não pode ser apagada). */
    boolean isAssignedToAnyUser(Long id);
}
