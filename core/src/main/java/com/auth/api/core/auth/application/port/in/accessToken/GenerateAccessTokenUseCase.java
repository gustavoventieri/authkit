package com.auth.api.core.auth.application.port.in.accessToken;

import java.util.List;

public interface GenerateAccessTokenUseCase {
    /**
     * @param role        nome da role do usuário (claim {@code role})
     * @param permissions nomes das permissions do usuário (claim {@code permissions}), para que outros
     *                    serviços autorizem só com o token
     * @param sessionId   publicId do refresh token da sessão; vai na claim {@code sid} para que
     *                    revogar a sessão também invalide os access tokens emitidos para ela.
     * @param passwordChangeRequired senha temporária: vai na claim {@code pwd_change} e limita o token
     */
    String execute(String userId, String role, List<String> permissions, String sessionId, boolean passwordChangeRequired);
}
