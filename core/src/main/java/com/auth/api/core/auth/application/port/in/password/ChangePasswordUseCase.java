package com.auth.api.core.auth.application.port.in.password;

import com.auth.api.core.auth.application.dto.response.AuthResponse;

import java.util.Optional;

public interface ChangePasswordUseCase {

    /**
     * Troca a senha de quem está logado, conferindo a atual, e encerra todas as sessões do usuário.
     *
     * <p>Se a senha era temporária (definida por um admin), a pessoa acabou de entrar com MFA: em vez de
     * mandar entrar de novo, devolve uma sessão nova, já sem a restrição de troca de senha.
     *
     * @param currentSessionId sid do access token de quem está trocando
     * @return a sessão nova quando a senha era temporária; vazio na troca normal
     */
    Optional<AuthResponse> execute(
            String userId,
            String currentPassword,
            String newPassword,
            String currentSessionId,
            String ip,
            String device
    );
}
