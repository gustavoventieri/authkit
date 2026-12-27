package com.auth.api.core.access.application.port.in.permission;

public interface DeletePermissionUseCase {
    void execute(String adminUserId, Long permissionId);
}
