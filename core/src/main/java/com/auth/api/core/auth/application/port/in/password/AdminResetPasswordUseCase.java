package com.auth.api.core.auth.application.port.in.password;

public interface AdminResetPasswordUseCase {
    /**
     * Troca a senha do usuário por uma temporária, encerra todas as sessões dele e exige a troca no
     * próximo acesso.
     *
     * @return a senha temporária, que só é mostrada ao admin nesta resposta
     */
    String execute(String adminUserId, String targetUserId);
}
