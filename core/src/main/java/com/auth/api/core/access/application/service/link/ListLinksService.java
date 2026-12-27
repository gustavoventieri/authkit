package com.auth.api.core.access.application.service.link;

import com.auth.api.core.access.application.port.in.link.ListLinksUseCase;
import com.auth.api.core.access.application.port.out.LinkPersistencePort;
import com.auth.api.core.access.domain.LinkDomain;

import java.util.List;

public class ListLinksService implements ListLinksUseCase {

    private final LinkPersistencePort linkPersistencePort;

    public ListLinksService(LinkPersistencePort linkPersistencePort) {
        this.linkPersistencePort = linkPersistencePort;
    }

    @Override
    public List<LinkDomain> execute() {
        return linkPersistencePort.findAll();
    }
}
