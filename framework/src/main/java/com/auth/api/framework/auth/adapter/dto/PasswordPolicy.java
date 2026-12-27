package com.auth.api.framework.auth.adapter.dto;

/** Regras de senha nova (cadastro e redefinição). O front exibe a mesma lista de requisitos. */
public final class PasswordPolicy {

    public static final String REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,72}$";

    public static final String MESSAGE = "Password must have 8 to 72 characters, with an uppercase letter, "
            + "a lowercase letter, a number and a special character";

    /** Limite do BCrypt: acima disso o hash não é gerado. */
    public static final int MAX_BYTES = 72;

    public static final String MAX_BYTES_MESSAGE =
            "Password must have at most 72 bytes (letters with accents and emoji take more than one)";

    private PasswordPolicy() {
    }
}
