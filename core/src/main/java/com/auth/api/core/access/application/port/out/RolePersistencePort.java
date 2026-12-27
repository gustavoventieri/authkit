package com.auth.api.core.access.application.port.out;

import com.auth.api.core.access.domain.RoleDomain;

import java.util.Optional;

public interface RolePersistencePort {

    Optional<RoleDomain> findByName(String name);
}
