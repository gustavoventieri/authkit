package com.auth.api.core.auth.application.port.in.refreshToken;

import com.auth.api.core.auth.application.dto.response.SessionResponse;

import java.util.List;

public interface ListSessionsUseCase {

    /**
     * @param userId           usuário autenticado
     * @param currentSessionId sessão da requisição atual, marcada como {@code current}
     */
    List<SessionResponse> execute(String userId, String currentSessionId);
}
