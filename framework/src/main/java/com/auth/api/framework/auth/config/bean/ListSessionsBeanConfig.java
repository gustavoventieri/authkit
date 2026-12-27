package com.auth.api.framework.auth.config.bean;

import com.auth.api.core.auth.application.port.in.refreshToken.ListSessionsUseCase;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.application.service.refreshToken.ListSessionsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ListSessionsBeanConfig {

    @Bean
    public ListSessionsUseCase listSessionsUseCase(RefreshTokenPersistencePort refreshTokenPersistencePort) {
        return new ListSessionsService(refreshTokenPersistencePort);
    }
}
