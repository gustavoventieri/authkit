package com.auth.api.core.user.application.port.in;

import com.auth.api.core.user.application.dto.CreatedUser;

public interface CreateUserByAdminUseCase {
    /**
     * @param role nome da role; vazio = USER
     */
    CreatedUser execute(String adminUserId, String name, String email, String role);
}
