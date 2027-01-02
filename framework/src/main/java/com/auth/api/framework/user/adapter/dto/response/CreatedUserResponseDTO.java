package com.auth.api.framework.user.adapter.dto.response;

import com.auth.api.core.user.application.dto.CreatedUser;

/** A senha temporária só aparece aqui: o admin repassa para a pessoa, que troca no primeiro acesso. */
public record CreatedUserResponseDTO(AdminUserResponseDTO user, String temporaryPassword) {
    public static CreatedUserResponseDTO from(CreatedUser created) {
        return new CreatedUserResponseDTO(AdminUserResponseDTO.from(created.user()), created.temporaryPassword());
    }
}
