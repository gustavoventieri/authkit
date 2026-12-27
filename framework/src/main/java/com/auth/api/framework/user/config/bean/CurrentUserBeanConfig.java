package com.auth.api.framework.user.config.bean;

import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.user.application.port.in.GetCurrentUserUseCase;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import com.auth.api.core.user.application.service.GetCurrentUserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CurrentUserBeanConfig {

    @Bean
    public GetCurrentUserUseCase getCurrentUserUseCase(
            UserAuthenticationPersistencePort userAuthenticationPersistencePort,
            PermissionPersistencePort permissionPersistencePort
    ) {
        return new GetCurrentUserService(userAuthenticationPersistencePort, permissionPersistencePort);
    }
}
