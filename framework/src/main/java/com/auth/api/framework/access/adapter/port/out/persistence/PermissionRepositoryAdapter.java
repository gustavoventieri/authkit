package com.auth.api.framework.access.adapter.port.out.persistence;

import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.framework.access.adapter.cast.PermissionCast;
import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringPermissionDataRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class PermissionRepositoryAdapter implements PermissionPersistencePort {

    private final SpringPermissionDataRepository springPermissionDataRepository;

    public PermissionRepositoryAdapter(SpringPermissionDataRepository springPermissionDataRepository) {
        this.springPermissionDataRepository = springPermissionDataRepository;
    }

    @Override
    public Optional<PermissionDomain> findById(Long id) {
        return springPermissionDataRepository.findById(id).map(PermissionCast::toDomain);
    }

    @Override
    public Optional<PermissionDomain> findByName(String name) {
        return springPermissionDataRepository.findByName(name).map(PermissionCast::toDomain);
    }

    @Override
    public List<PermissionDomain> findAll() {
        return springPermissionDataRepository.findAll(Sort.by("name")).stream()
                .map(PermissionCast::toDomain)
                .toList();
    }

    @Override
    public boolean existsByName(String name) {
        return springPermissionDataRepository.existsByName(name);
    }

    @Override
    public PermissionDomain save(PermissionDomain permission) {
        return PermissionCast.toDomain(springPermissionDataRepository.save(PermissionCast.toEntity(permission)));
    }

    @Override
    public void deleteById(Long id) {
        springPermissionDataRepository.deleteById(id);
    }

    @Override
    public List<PermissionDomain> findByUserId(String userId) {
        return springPermissionDataRepository.findByUserId(userId).stream()
                .map(PermissionCast::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void grantToUser(String userId, Long permissionId) {
        springPermissionDataRepository.grantToUser(userId, permissionId);
    }

    @Override
    @Transactional
    public void revokeFromUser(String userId, Long permissionId) {
        springPermissionDataRepository.revokeFromUser(userId, permissionId);
    }
}
