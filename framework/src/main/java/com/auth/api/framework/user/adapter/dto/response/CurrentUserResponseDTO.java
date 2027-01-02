package com.auth.api.framework.user.adapter.dto.response;

import com.auth.api.core.user.application.dto.response.CurrentUserResponse;

import java.util.List;

public record CurrentUserResponseDTO(
        String id,
        String name,
        String email,
        String role,
        List<String> permissions,
        /** Senha temporária: o front leva a pessoa para a troca antes de qualquer outra tela. */
        boolean mustChangePassword
) {

    public static CurrentUserResponseDTO from(CurrentUserResponse response) {
        return new CurrentUserResponseDTO(
                response.id(),
                response.name(),
                response.email(),
                response.role(),
                response.permissions(),
                response.mustChangePassword()
        );
    }
}
