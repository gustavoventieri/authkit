package com.auth.api.core.auth.application.port.in.password;

public interface ChangePasswordUseCase {

    /** Troca a senha de quem está logado, conferindo a atual; encerra todas as sessões do usuário. */
    void execute(String userId, String currentPassword, String newPassword);
}
