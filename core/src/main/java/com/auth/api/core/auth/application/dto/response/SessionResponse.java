package com.auth.api.core.auth.application.dto.response;

import java.time.LocalDateTime;

/**
 * Sessão ativa do usuário ("dispositivos conectados").
 *
 * @param sessionId publicId do refresh token; é o id usado em DELETE /sessions/revoke/{sessionId}
 * @param current   true para a sessão que fez a requisição (claim sid do access token)
 */
public record SessionResponse(
        String sessionId,
        String device,
        String ip,
        LocalDateTime createdAt,
        LocalDateTime expiresAt,
        boolean current
) {
}
