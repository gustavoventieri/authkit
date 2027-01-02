package com.auth.api.framework.access.adapter.dto.response;

import com.auth.api.core.access.domain.LinkDomain;

/** O que o usuário vê no hub: sem expor quais roles/permissions dão acesso ao link. */
public record HubLinkResponseDTO(
        Long id,
        String name,
        String url,
        String description,
        /** Uma palavra para lembrar o que é o app; pode ser nula. */
        String tag
) {

    public static HubLinkResponseDTO from(LinkDomain link) {
        return new HubLinkResponseDTO(link.id(), link.name(), link.url(), link.description(), link.tag());
    }
}
