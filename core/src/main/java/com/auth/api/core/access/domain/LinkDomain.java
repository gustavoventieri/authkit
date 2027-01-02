package com.auth.api.core.access.domain;

import com.auth.api.core.shared.exception.BusinessException;
import lombok.Builder;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Link do hub.
 *
 * @param roles       nomes das roles que veem o link (ex.: USER = todos os usuários)
 * @param permissions nomes das permissions que veem o link (ex.: financial)
 * @param active      link desativado não aparece no hub para ninguém
 * @param tag         uma palavra que ajuda a lembrar o que é o app (ex.: Finance); opcional
 */
@Builder(toBuilder = true)
public record LinkDomain(
        Long id,
        String name,
        String url,
        String description,
        String tag,
        boolean active,
        Set<String> roles,
        Set<String> permissions,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    /** Uma palavra só: letras (com acento), números ou hífen, até 24 caracteres. */
    private static final Pattern TAG_PATTERN = Pattern.compile("^[\\p{L}\\p{N}-]{1,24}$");


    public LinkDomain {
        roles = roles == null ? Set.of() : Set.copyOf(roles);
        permissions = permissions == null ? Set.of() : Set.copyOf(permissions);
    }

    public static LinkDomain create(
            String name,
            String url,
            String description,
            String tag,
            boolean active,
            Set<String> roles,
            Set<String> permissions
    ) {
        LocalDateTime now = LocalDateTime.now();
        return new LinkDomain(null, requireName(name), requireSafeUrl(url), blankToNull(description),
                normalizeTag(tag), active, roles, permissions, now, now);
    }

    public LinkDomain update(
            String name,
            String url,
            String description,
            String tag,
            boolean active,
            Set<String> roles,
            Set<String> permissions
    ) {
        return new LinkDomain(id, requireName(name), requireSafeUrl(url), blankToNull(description),
                normalizeTag(tag), active, roles, permissions, createdAt, LocalDateTime.now());
    }

    static String normalizeTag(String tag) {
        String value = blankToNull(tag);
        if (value != null && !TAG_PATTERN.matcher(value).matches()) {
            throw new BusinessException("Link tag must be a single word (letters, digits or hyphens), up to 24 characters");
        }
        return value;
    }

    private static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("Link name is required");
        }
        return name.trim();
    }

    /**
     * Só http/https com host: o hub renderiza o link no navegador, então "javascript:" ou "data:"
     * virariam XSS para quem clicasse.
     */
    static String requireSafeUrl(String url) {
        try {
            URI uri = new URI(url == null ? "" : url.trim());
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);

            if (!(scheme.equals("http") || scheme.equals("https")) || uri.getHost() == null) {
                throw new BusinessException("Link URL must be an absolute http or https URL");
            }
            return uri.toString();
        } catch (URISyntaxException ex) {
            throw new BusinessException("Link URL is invalid");
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
