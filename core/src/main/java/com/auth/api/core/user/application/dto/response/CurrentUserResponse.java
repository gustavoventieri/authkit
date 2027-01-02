package com.auth.api.core.user.application.dto.response;

import java.util.List;

public record CurrentUserResponse(
        String id,
        String name,
        String email,
        String role,
        List<String> permissions,
        boolean mustChangePassword
) {
}
