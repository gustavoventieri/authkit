package com.auth.api.framework.access.adapter.port.out.persistence;

import com.auth.api.core.access.application.port.out.LinkPersistencePort;
import com.auth.api.core.access.domain.LinkDomain;
import com.auth.api.framework.access.adapter.cast.LinkCast;
import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringLinkDataRepository;
import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringPermissionDataRepository;
import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringRoleDataRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class LinkRepositoryAdapter implements LinkPersistencePort {

    private final SpringLinkDataRepository springLinkDataRepository;
    private final SpringRoleDataRepository springRoleDataRepository;
    private final SpringPermissionDataRepository springPermissionDataRepository;

    public LinkRepositoryAdapter(
            SpringLinkDataRepository springLinkDataRepository,
            SpringRoleDataRepository springRoleDataRepository,
            SpringPermissionDataRepository springPermissionDataRepository
    ) {
        this.springLinkDataRepository = springLinkDataRepository;
        this.springRoleDataRepository = springRoleDataRepository;
        this.springPermissionDataRepository = springPermissionDataRepository;
    }

    @Override
    public List<LinkDomain> findAll() {
        return springLinkDataRepository.findAllByOrderByNameAsc().stream().map(LinkCast::toDomain).toList();
    }

    @Override
    public List<LinkDomain> findAllActive() {
        return springLinkDataRepository.findAllByActiveTrueOrderByNameAsc().stream().map(LinkCast::toDomain).toList();
    }

    @Override
    public Optional<LinkDomain> findById(Long id) {
        return springLinkDataRepository.findById(id).map(LinkCast::toDomain);
    }

    @Override
    public LinkDomain save(LinkDomain link) {
        return LinkCast.toDomain(springLinkDataRepository.save(LinkCast.toEntity(
                link,
                springRoleDataRepository.findAllByNameIn(link.roles()),
                springPermissionDataRepository.findAllByNameIn(link.permissions())
        )));
    }

    @Override
    public void deleteById(Long id) {
        springLinkDataRepository.deleteById(id);
    }
}
