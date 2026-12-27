package com.auth.api.framework.auth.adapter.dto;

import com.auth.api.framework.shared.validation.NoEmoji;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MfaRecoveryCodeRequestValidator(

        @NotBlank(message = "MFA token is required")
        @Size(max = 128, message = "MFA token is invalid")
        @NoEmoji
        String mfaToken,

        @NotBlank(message = "Recovery code is required")
        @Size(max = 32, message = "Recovery code is invalid")
        @NoEmoji
        String recoveryCode

) {
}
