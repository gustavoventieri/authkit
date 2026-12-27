package com.auth.api.core.access.domain;

import com.auth.api.core.shared.exception.BusinessException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Role do usuário (RBAC). Os nomes são normalizados em maiúsculas: "finance" vira "FINANCE".
 *
 * <p>{@link #ADMIN} e {@link #USER} são roles do sistema: o código depende delas (o ADMIN acessa
 * tudo e o USER é atribuído no cadastro), por isso não podem ser renomeadas nem apagadas.
 */
public record RoleDomain(
        Long id,
        String name
) {

    public static final String ADMIN = "ADMIN";
    public static final String USER = "USER";

    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Z][A-Z0-9_]{1,49}$");

    public static RoleDomain create(String name) {
        return new RoleDomain(null, normalize(name));
    }

    public RoleDomain rename(String newName) {
        if (isSystemRole()) {
            throw new BusinessException("System roles cannot be renamed");
        }
        return new RoleDomain(id, normalize(newName));
    }

    public boolean isAdmin() {
        return ADMIN.equals(name);
    }

    public boolean isSystemRole() {
        return ADMIN.equals(name) || USER.equals(name);
    }

    public static String normalize(String name) {
        String normalized = name == null ? "" : name.trim().toUpperCase(Locale.ROOT);
        if (!NAME_PATTERN.matcher(normalized).matches()) {
            throw new BusinessException(
                    "Role name must have 2-50 characters: letters, digits or underscore, starting with a letter");
        }
        return normalized;
    }
}
