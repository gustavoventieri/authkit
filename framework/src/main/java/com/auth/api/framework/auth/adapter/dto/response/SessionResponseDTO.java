package com.auth.api.framework.auth.adapter.dto.response;

import com.auth.api.core.auth.application.dto.response.SessionResponse;

import java.time.LocalDateTime;

public record SessionResponseDTO(
        String sessionId,
        String device,
        String ip,
        LocalDateTime createdAt,
        LocalDateTime expiresAt,
        boolean current
) {

    public static SessionResponseDTO from(SessionResponse response) {
        return new SessionResponseDTO(
                response.sessionId(),
                response.device(),
                response.ip(),
                response.createdAt(),
                response.expiresAt(),
                response.current()
        );
    }
}
