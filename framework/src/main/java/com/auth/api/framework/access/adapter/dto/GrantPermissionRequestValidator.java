package com.auth.api.framework.access.adapter.dto;

import jakarta.validation.constraints.NotBlank;

/** @param permission nome da permission a conceder (ex.: "financial"). */
public record GrantPermissionRequestValidator(

        @NotBlank(message = "Permission is required")
        String permission

) {
}
