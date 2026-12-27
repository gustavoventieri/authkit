package com.auth.api.framework.auth.adapter.dto;

import com.auth.api.framework.shared.validation.NoEmoji;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ResendVerificationCodeRequestValidator(

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @NoEmoji
        String email

) {
}
