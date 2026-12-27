package com.auth.api.framework.access.adapter.dto;

import com.auth.api.framework.shared.validation.NoEmoji;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** @param name nome da role; é normalizado em maiúsculas (ex.: "finance" vira "FINANCE"). */
public record RoleRequestValidator(

        @NotBlank(message = "Name is required")
        @Size(max = 50, message = "Name must have at most 50 characters")
        @NoEmoji
        String name

) {
}
