package com.auth.api.framework.access.adapter.port.out.persistence;

import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.framework.access.adapter.cast.RoleCast;
import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringRoleDataRepository;
import com.auth.api.framework.user.adapter.port.out.persistence.SpringUserDataRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class RoleRepositoryAdapter implements RolePersistencePort {

    private final SpringRoleDataRepository springRoleDataRepository;
    private final SpringUserDataRepository springUserDataRepository;

    public RoleRepositoryAdapter(
            SpringRoleDataRepository springRoleDataRepository,
            SpringUserDataRepository springUserDataRepository
    ) {
        this.springRoleDataRepository = springRoleDataRepository;
        this.springUserDataRepository = springUserDataRepository;
    }

    @Override
    public Optional<RoleDomain> findByName(String name) {
        return springRoleDataRepository.findByName(name).map(RoleCast::toDomain);
    }

    @Override
    public Optional<RoleDomain> findById(Long id) {
        return springRoleDataRepository.findById(id).map(RoleCast::toDomain);
    }

    @Override
    public List<RoleDomain> findAll() {
        return springRoleDataRepository.findAll(Sort.by("name")).stream()
                .map(RoleCast::toDomain)
                .toList();
    }

    @Override
    public boolean existsByName(String name) {
        return springRoleDataRepository.existsByName(name);
    }

    @Override
    public RoleDomain save(RoleDomain role) {
        return RoleCast.toDomain(springRoleDataRepository.save(RoleCast.toEntity(role)));
    }

    @Override
    public void deleteById(Long id) {
        springRoleDataRepository.deleteById(id);
    }

    @Override
    public boolean isAssignedToAnyUser(Long id) {
        return springUserDataRepository.existsByRole_Id(id);
    }
}
