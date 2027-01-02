package com.auth.api.core.access.application.service.link;

import com.auth.api.core.access.application.dto.command.LinkCommand;
import com.auth.api.core.access.application.port.in.link.UpdateLinkUseCase;
import com.auth.api.core.access.application.port.out.LinkPersistencePort;
import com.auth.api.core.access.domain.LinkDomain;
import com.auth.api.core.shared.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UpdateLinkService implements UpdateLinkUseCase {

    private final LinkPersistencePort linkPersistencePort;
    private final LinkTargetsResolver linkTargetsResolver;

    public UpdateLinkService(LinkPersistencePort linkPersistencePort, LinkTargetsResolver linkTargetsResolver) {
        this.linkPersistencePort = linkPersistencePort;
        this.linkTargetsResolver = linkTargetsResolver;
    }

    @Override
    public LinkDomain execute(String adminUserId, Long linkId, LinkCommand command) {
        LinkDomain current = linkPersistencePort.findById(linkId)
                .orElseThrow(() -> new NotFoundException("Link not found"));

        LinkDomain updated = current.update(
                command.name(),
                command.url(),
                command.description(),
                command.tag(),
                command.active(),
                linkTargetsResolver.roles(command.roles()),
                linkTargetsResolver.permissions(command.permissions())
        );

        LinkDomain saved = linkPersistencePort.save(updated);
        log.warn("AUDIT link_updated admin={} link={} url={} active={} roles={} permissions={}",
                adminUserId, saved.id(), saved.url(), saved.active(), saved.roles(), saved.permissions());
        return saved;
    }
}
