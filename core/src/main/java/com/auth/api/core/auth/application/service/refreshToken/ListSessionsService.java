package com.auth.api.core.auth.application.service.refreshToken;

import com.auth.api.core.auth.application.dto.response.SessionResponse;
import com.auth.api.core.auth.application.port.in.refreshToken.ListSessionsUseCase;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;

import java.util.List;

public class ListSessionsService implements ListSessionsUseCase {

    private final RefreshTokenPersistencePort refreshTokenPersistencePort;

    public ListSessionsService(RefreshTokenPersistencePort refreshTokenPersistencePort) {
        this.refreshTokenPersistencePort = refreshTokenPersistencePort;
    }

    @Override
    public List<SessionResponse> execute(String userId, String currentSessionId) {
        return refreshTokenPersistencePort.findActiveByUserId(userId).stream()
                .map(session -> new SessionResponse(
                        session.publicId(),
                        session.device(),
                        session.ip(),
                        session.createdAt(),
                        session.expiresAt(),
                        session.publicId().equals(currentSessionId)
                ))
                .toList();
    }
}
