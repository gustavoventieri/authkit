package com.auth.api.core.auth.application.port.in.password;

/** Gera uma senha aleatória que cumpre a política de senha, para contas criadas ou redefinidas por um admin. */
public interface GenerateTemporaryPasswordUseCase {
    String execute();
}
