package com.auth.api.framework.user.config.bean;

import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.auth.application.port.in.password.GenerateTemporaryPasswordUseCase;
import com.auth.api.core.auth.application.port.in.password.HashPasswordUseCase;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailTemplateUseCase;
import com.auth.api.core.shared.transaction.TransactionManager;
import com.auth.api.core.user.application.port.in.CreateUserByAdminUseCase;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import com.auth.api.core.user.application.service.CreateUserByAdminService;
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

    @Bean
    public CreateUserByAdminUseCase createUserByAdminUseCase(
            UserAuthenticationPersistencePort userAuthenticationPersistencePort,
            RolePersistencePort rolePersistencePort,
            HashPasswordUseCase hashPasswordUseCase,
            GenerateTemporaryPasswordUseCase generateTemporaryPasswordUseCase,
            TransactionManager transactionManager,
            EmailPort emailPort,
            EmailTemplateUseCase emailTemplateUseCase
    ) {
        return new CreateUserByAdminService(
                userAuthenticationPersistencePort,
                rolePersistencePort,
                hashPasswordUseCase,
                generateTemporaryPasswordUseCase,
                transactionManager,
                emailPort,
                emailTemplateUseCase
        );
    }
}
