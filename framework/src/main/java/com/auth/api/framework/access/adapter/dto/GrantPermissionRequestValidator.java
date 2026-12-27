package com.auth.api.framework.access.adapter.dto;

import com.auth.api.framework.shared.validation.NoEmoji;
import jakarta.validation.constraints.NotBlank;

/** @param permission nome da permission a conceder (ex.: "financial"). */
public record GrantPermissionRequestValidator(

        @NotBlank(message = "Permission is required")
        @NoEmoji
        String permission

) {
}
