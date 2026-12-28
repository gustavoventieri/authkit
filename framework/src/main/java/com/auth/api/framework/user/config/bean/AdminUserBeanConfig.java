package com.auth.api.framework.user.config.bean;

import com.auth.api.core.user.application.port.in.ListUsersUseCase;
import com.auth.api.core.user.application.port.out.UserListingPersistencePort;
import com.auth.api.core.user.application.service.ListUsersService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminUserBeanConfig {

    @Bean
    public ListUsersUseCase listUsersUseCase(UserListingPersistencePort userListingPersistencePort) {
        return new ListUsersService(userListingPersistencePort);
    }
}
