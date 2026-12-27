package com.auth.api.core.access.application.port.in.permission;

public interface RevokeUserPermissionUseCase {

    /** Vale no hub na hora e no access token a partir da próxima renovação (até JWT_EXPIRATION_TIME). */
    void execute(String adminUserId, String userId, String permissionName);
}
