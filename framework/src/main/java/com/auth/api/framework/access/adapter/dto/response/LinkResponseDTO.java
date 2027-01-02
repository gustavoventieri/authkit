package com.auth.api.framework.access.adapter.dto.response;

import com.auth.api.core.access.domain.LinkDomain;

import java.time.LocalDateTime;
import java.util.List;

/** Visão de administração do link, com quem pode vê-lo. */
public record LinkResponseDTO(
        Long id,
        String name,
        String url,
        String description,
        String tag,
        boolean active,
        List<String> roles,
        List<String> permissions,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static LinkResponseDTO from(LinkDomain link) {
        return new LinkResponseDTO(
                link.id(),
                link.name(),
                link.url(),
                link.description(),
                link.tag(),
                link.active(),
                link.roles().stream().sorted().toList(),
                link.permissions().stream().sorted().toList(),
                link.createdAt(),
                link.updatedAt()
        );
    }
}
