package com.auth.api.framework.access.config.bean;

import com.auth.api.core.access.application.port.in.permission.*;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.application.service.permission.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PermissionBeanConfig {

    @Bean
    public ListPermissionsUseCase listPermissionsUseCase(PermissionPersistencePort permissionPersistencePort) {
        return new ListPermissionsService(permissionPersistencePort);
    }

    @Bean
    public CreatePermissionUseCase createPermissionUseCase(PermissionPersistencePort permissionPersistencePort) {
        return new CreatePermissionService(permissionPersistencePort);
    }

    @Bean
    public UpdatePermissionUseCase updatePermissionUseCase(PermissionPersistencePort permissionPersistencePort) {
        return new UpdatePermissionService(permissionPersistencePort);
    }

    @Bean
    public DeletePermissionUseCase deletePermissionUseCase(PermissionPersistencePort permissionPersistencePort) {
        return new DeletePermissionService(permissionPersistencePort);
    }
}
