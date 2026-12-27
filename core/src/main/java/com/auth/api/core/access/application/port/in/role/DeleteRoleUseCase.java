package com.auth.api.core.access.application.port.in.role;

public interface DeleteRoleUseCase {
    void execute(String adminUserId, Long roleId);
}
