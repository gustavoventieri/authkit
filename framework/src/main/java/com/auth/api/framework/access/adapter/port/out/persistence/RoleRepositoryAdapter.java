package com.auth.api.framework.access.adapter.port.out.persistence;

import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.framework.access.adapter.cast.RoleCast;
import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringRoleDataRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class RoleRepositoryAdapter implements RolePersistencePort {

    private final SpringRoleDataRepository springRoleDataRepository;

    public RoleRepositoryAdapter(SpringRoleDataRepository springRoleDataRepository) {
        this.springRoleDataRepository = springRoleDataRepository;
    }

    @Override
    public Optional<RoleDomain> findByName(String name) {
        return springRoleDataRepository.findByName(name).map(RoleCast::toDomain);
    }
}
