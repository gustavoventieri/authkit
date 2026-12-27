package com.auth.api.framework.auth.adapter.dto;

import com.auth.api.framework.shared.validation.NoEmoji;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignUpRequestValidator(
        @NotBlank(message = "Name is required")
        @Size(
                min = 3,
                max = 100,
                message = "Name must have between 3 and 100 characters"
        )
        @NoEmoji
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        // Mesmo tamanho da coluna tb_users.email: acima disso o insert falhava com 500
        @Size(max = 255, message = "Email must not exceed 255 characters")
        @NoEmoji
        String email,


        @NotBlank(message = "Password is required")
        @Pattern(regexp = PasswordPolicy.REGEX, message = PasswordPolicy.MESSAGE)
        @MaxUtf8Bytes(value = PasswordPolicy.MAX_BYTES, message = PasswordPolicy.MAX_BYTES_MESSAGE)
        @NoEmoji
        String password

) {
}
