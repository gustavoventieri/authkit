package com.auth.api.framework.auth.adapter.dto;

import com.auth.api.framework.shared.validation.NoEmoji;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequestValidator(

        // Só o limite do login: a senha atual pode ser anterior à política de hoje
        @NotBlank(message = "Current password is required")
        @Size(max = 255, message = "Current password must not exceed 255 characters")
        @NoEmoji
        String currentPassword,

        @NotBlank(message = "New password is required")
        @Pattern(regexp = PasswordPolicy.REGEX, message = PasswordPolicy.MESSAGE)
        @MaxUtf8Bytes(value = PasswordPolicy.MAX_BYTES, message = PasswordPolicy.MAX_BYTES_MESSAGE)
        @NoEmoji
        String newPassword

) {
}
