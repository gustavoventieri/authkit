package com.auth.api.core.access.application.service.link;

import com.auth.api.core.access.application.dto.command.LinkCommand;
import com.auth.api.core.access.application.port.in.link.CreateLinkUseCase;
import com.auth.api.core.access.application.port.out.LinkPersistencePort;
import com.auth.api.core.access.domain.LinkDomain;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CreateLinkService implements CreateLinkUseCase {

    private final LinkPersistencePort linkPersistencePort;
    private final LinkTargetsResolver linkTargetsResolver;

    public CreateLinkService(LinkPersistencePort linkPersistencePort, LinkTargetsResolver linkTargetsResolver) {
        this.linkPersistencePort = linkPersistencePort;
        this.linkTargetsResolver = linkTargetsResolver;
    }

    @Override
    public LinkDomain execute(String adminUserId, LinkCommand command) {
        LinkDomain link = LinkDomain.create(
                command.name(),
                command.url(),
                command.description(),
                command.tag(),
                command.active(),
                linkTargetsResolver.roles(command.roles()),
                linkTargetsResolver.permissions(command.permissions())
        );

        LinkDomain saved = linkPersistencePort.save(link);
        log.warn("AUDIT link_created admin={} link={} url={} roles={} permissions={}",
                adminUserId, saved.id(), saved.url(), saved.roles(), saved.permissions());
        return saved;
    }
}
