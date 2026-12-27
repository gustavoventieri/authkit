package com.auth.api.framework.access.config.bean;

import com.auth.api.core.access.application.port.in.hub.GetHubUseCase;
import com.auth.api.core.access.application.port.out.LinkPersistencePort;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.application.service.hub.GetHubService;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HubBeanConfig {

    @Bean
    public GetHubUseCase getHubUseCase(
            UserAuthenticationPersistencePort userAuthenticationPersistencePort,
            PermissionPersistencePort permissionPersistencePort,
            LinkPersistencePort linkPersistencePort
    ) {
        return new GetHubService(userAuthenticationPersistencePort, permissionPersistencePort, linkPersistencePort);
    }
}
