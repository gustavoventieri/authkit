package com.auth.api.framework.access.adapter.dto;

import com.auth.api.framework.shared.validation.NoEmoji;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** @param name nome da permission; é normalizado em minúsculas (ex.: "Financial" vira "financial"). */
public record PermissionRequestValidator(

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must have at most 100 characters")
        @NoEmoji
        String name

) {
}
