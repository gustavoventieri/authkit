package com.auth.api.core.user.application.service;

import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.user.application.dto.response.CurrentUserResponse;
import com.auth.api.core.user.application.port.in.GetCurrentUserUseCase;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import com.auth.api.core.user.domain.UserDomain;

/** Role e permissions vêm do banco, não do token: refletem na hora as mudanças de um admin. */
public class GetCurrentUserService implements GetCurrentUserUseCase {

    private final UserAuthenticationPersistencePort userAuthenticationPersistencePort;
    private final PermissionPersistencePort permissionPersistencePort;

    public GetCurrentUserService(
            UserAuthenticationPersistencePort userAuthenticationPersistencePort,
            PermissionPersistencePort permissionPersistencePort
    ) {
        this.userAuthenticationPersistencePort = userAuthenticationPersistencePort;
        this.permissionPersistencePort = permissionPersistencePort;
    }

    @Override
    public CurrentUserResponse execute(String userId) {
        UserDomain user = userAuthenticationPersistencePort.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return new CurrentUserResponse(
                user.id(),
                user.name(),
                user.email(),
                user.role().name(),
                permissionPersistencePort.findByUserId(user.id()).stream().map(PermissionDomain::name).toList(),
                user.mustChangePassword()
        );
    }
}
