package com.auth.api.core.access.application.port.out;

import com.auth.api.core.access.domain.LinkDomain;

import java.util.List;
import java.util.Optional;

public interface LinkPersistencePort {

    List<LinkDomain> findAll();

    List<LinkDomain> findAllActive();

    Optional<LinkDomain> findById(Long id);

    /** As roles e permissions do link são referenciadas pelo nome e já devem existir. */
    LinkDomain save(LinkDomain link);

    void deleteById(Long id);
}
