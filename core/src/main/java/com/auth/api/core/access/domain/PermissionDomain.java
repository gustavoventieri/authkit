package com.auth.api.core.access.domain;

import com.auth.api.core.shared.exception.BusinessException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Permission atribuível a usuários e a links do hub. O nome vai na claim {@code permissions} do
 * access token, então é normalizado em minúsculas para os consumidores compararem sem ambiguidade
 * (ex.: "Financial" vira "financial", "reports.read" continua igual).
 */
public record PermissionDomain(
        Long id,
        String name
) {

    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-z][a-z0-9._-]{1,99}$");

    public static PermissionDomain create(String name) {
        return new PermissionDomain(null, normalize(name));
    }

    public PermissionDomain rename(String newName) {
        return new PermissionDomain(id, normalize(newName));
    }

    public static String normalize(String name) {
        String normalized = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        if (!NAME_PATTERN.matcher(normalized).matches()) {
            throw new BusinessException(
                    "Permission name must have 2-100 characters: letters, digits, '.', '_' or '-', starting with a letter");
        }
        return normalized;
    }
}
