package com.auth.api.core.auth.application.port.in.emailVerification;

public interface ResendEmailVerificationCodeUseCase {

    /**
     * Envia um novo código para uma conta ainda não verificada. A resposta é sempre a mesma,
     * exista o e-mail ou não.
     */
    String execute(String email);
}
