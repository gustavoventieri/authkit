package com.auth.api.framework.access.config.bean;

import com.auth.api.core.access.application.port.in.link.CreateLinkUseCase;
import com.auth.api.core.access.application.port.in.link.DeleteLinkUseCase;
import com.auth.api.core.access.application.port.in.link.ListLinksUseCase;
import com.auth.api.core.access.application.port.in.link.UpdateLinkUseCase;
import com.auth.api.core.access.application.port.out.LinkPersistencePort;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.access.application.service.link.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LinkBeanConfig {

    @Bean
    public LinkTargetsResolver linkTargetsResolver(
            RolePersistencePort rolePersistencePort,
            PermissionPersistencePort permissionPersistencePort
    ) {
        return new LinkTargetsResolver(rolePersistencePort, permissionPersistencePort);
    }

    @Bean
    public ListLinksUseCase listLinksUseCase(LinkPersistencePort linkPersistencePort) {
        return new ListLinksService(linkPersistencePort);
    }

    @Bean
    public CreateLinkUseCase createLinkUseCase(LinkPersistencePort linkPersistencePort, LinkTargetsResolver resolver) {
        return new CreateLinkService(linkPersistencePort, resolver);
    }

    @Bean
    public UpdateLinkUseCase updateLinkUseCase(LinkPersistencePort linkPersistencePort, LinkTargetsResolver resolver) {
        return new UpdateLinkService(linkPersistencePort, resolver);
    }

    @Bean
    public DeleteLinkUseCase deleteLinkUseCase(LinkPersistencePort linkPersistencePort) {
        return new DeleteLinkService(linkPersistencePort);
    }
}
