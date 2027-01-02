package com.auth.api.core.access.application.dto.command;

import java.util.Set;

/**
 * Dados para criar ou atualizar um link do hub.
 *
 * @param roles       nomes das roles que veem o link
 * @param permissions nomes das permissions que veem o link
 */
public record LinkCommand(
        String name,
        String url,
        String description,
        String tag,
        boolean active,
        Set<String> roles,
        Set<String> permissions
) {
}
