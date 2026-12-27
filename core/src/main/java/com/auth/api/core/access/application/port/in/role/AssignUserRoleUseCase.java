package com.auth.api.core.access.application.port.in.role;

public interface AssignUserRoleUseCase {

    /**
     * Troca a role do usuário. A role nova vale no hub na hora e no access token a partir da
     * próxima renovação (até JWT_EXPIRATION_TIME).
     */
    void execute(String adminUserId, String userId, String roleName);
}
