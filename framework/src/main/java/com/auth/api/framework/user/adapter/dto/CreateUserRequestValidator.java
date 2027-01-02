package com.auth.api.framework.user.adapter.dto;

import com.auth.api.framework.shared.validation.NoEmoji;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Mesmas regras de nome e e-mail do antigo cadastro público; a senha é gerada pela API. */
public record CreateUserRequestValidator(
        @NotBlank(message = "Name is required")
        @Size(min = 3, max = 100, message = "Name must have between 3 and 100 characters")
        @NoEmoji
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        @NoEmoji
        String email,

        /** Opcional: sem role, a conta nasce USER. */
        @Size(max = 50, message = "Role must have at most 50 characters")
        @NoEmoji
        String role
) {
}
