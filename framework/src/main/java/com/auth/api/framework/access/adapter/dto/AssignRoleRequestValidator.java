package com.auth.api.framework.access.adapter.dto;

import jakarta.validation.constraints.NotBlank;

/** @param role nome da role a atribuir ao usuário (ex.: "ADMIN"). */
public record AssignRoleRequestValidator(

        @NotBlank(message = "Role is required")
        String role

) {
}
