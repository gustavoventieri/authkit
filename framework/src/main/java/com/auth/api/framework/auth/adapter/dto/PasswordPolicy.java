package com.auth.api.framework.auth.adapter.dto;

/** Regras de senha nova (cadastro e redefinição). O front exibe a mesma lista de requisitos. */
public final class PasswordPolicy {

    public static final String REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,255}$";

    public static final String MESSAGE = "Password must have 8 to 255 characters, with an uppercase letter, "
            + "a lowercase letter, a number and a special character";

    private PasswordPolicy() {
    }
}
