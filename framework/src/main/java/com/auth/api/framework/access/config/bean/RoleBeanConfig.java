package com.auth.api.framework.access.config.bean;

import com.auth.api.core.access.application.port.in.role.*;
import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.access.application.service.role.*;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoleBeanConfig {

    @Bean
    public ListRolesUseCase listRolesUseCase(RolePersistencePort rolePersistencePort) {
        return new ListRolesService(rolePersistencePort);
    }

    @Bean
    public CreateRoleUseCase createRoleUseCase(RolePersistencePort rolePersistencePort) {
        return new CreateRoleService(rolePersistencePort);
    }

    @Bean
    public UpdateRoleUseCase updateRoleUseCase(RolePersistencePort rolePersistencePort) {
        return new UpdateRoleService(rolePersistencePort);
    }

    @Bean
    public DeleteRoleUseCase deleteRoleUseCase(RolePersistencePort rolePersistencePort) {
        return new DeleteRoleService(rolePersistencePort);
    }

    @Bean
    public AssignUserRoleUseCase assignUserRoleUseCase(
            RolePersistencePort rolePersistencePort,
            UserAuthenticationPersistencePort userAuthenticationPersistencePort
    ) {
        return new AssignUserRoleService(rolePersistencePort, userAuthenticationPersistencePort);
    }
}
