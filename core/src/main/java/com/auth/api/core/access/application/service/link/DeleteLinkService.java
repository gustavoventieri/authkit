package com.auth.api.core.access.application.service.link;

import com.auth.api.core.access.application.port.in.link.DeleteLinkUseCase;
import com.auth.api.core.access.application.port.out.LinkPersistencePort;
import com.auth.api.core.access.domain.LinkDomain;
import com.auth.api.core.shared.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteLinkService implements DeleteLinkUseCase {

    private final LinkPersistencePort linkPersistencePort;

    public DeleteLinkService(LinkPersistencePort linkPersistencePort) {
        this.linkPersistencePort = linkPersistencePort;
    }

    @Override
    public void execute(String adminUserId, Long linkId) {
        LinkDomain link = linkPersistencePort.findById(linkId)
                .orElseThrow(() -> new NotFoundException("Link not found"));

        linkPersistencePort.deleteById(linkId);
        log.warn("AUDIT link_deleted admin={} link={} url={}", adminUserId, link.id(), link.url());
    }
}
