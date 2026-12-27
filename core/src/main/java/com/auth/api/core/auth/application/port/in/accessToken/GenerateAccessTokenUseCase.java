package com.auth.api.core.auth.application.port.in.accessToken;

public interface GenerateAccessTokenUseCase {
    /**
     * @param sessionId publicId do refresh token da sessão; vai na claim {@code sid} para que
     *                  revogar a sessão também invalide os access tokens emitidos para ela.
     */
    String execute(String userId, String role, String sessionId);
}
