package com.auth.api.framework.access.adapter.dto;

import com.auth.api.framework.shared.validation.NoEmoji;
import com.auth.api.core.access.application.dto.command.LinkCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * @param roles       roles que veem o link (ex.: ["USER"] = todos os usuários)
 * @param permissions permissions que veem o link (ex.: ["financial"])
 */
public record LinkRequestValidator(

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must have at most 100 characters")
        @NoEmoji
        String name,

        @NotBlank(message = "URL is required")
        @Size(max = 2048, message = "URL must have at most 2048 characters")
        @NoEmoji
        String url,

        @Size(max = 500, message = "Description must have at most 500 characters")
        @NoEmoji
        String description,

        /** Uma palavra para lembrar o que é o app (ex.: Finance); opcional. */
        @Size(max = 24, message = "Tag must have at most 24 characters")
        @Pattern(regexp = "^[\\p{L}\\p{N}-]*$", message = "Tag must be a single word (letters, digits or hyphens)")
        String tag,

        @NotNull(message = "Active is required")
        Boolean active,

        Set<@NoEmoji String> roles,

        Set<@NoEmoji String> permissions

) {

    public LinkCommand toCommand() {
        return new LinkCommand(name, url, description, tag, active, roles, permissions);
    }
}
