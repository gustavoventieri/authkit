package com.auth.api.framework.auth.adapter.port.out.blacklist;

import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Usado com BLACK_LIST_ENABLED=false: nada é gravado e nenhum token é bloqueado. Revogar uma sessão
 * continua impedindo novos access tokens (o refresh token é revogado no banco), mas os já emitidos
 * valem até expirar.
 */
@Component
@ConditionalOnProperty(name = "app.security.blacklist.enabled", havingValue = "false")
public class NoOpAccessTokenBlacklistAdapter implements AccessTokenBlacklistPort {

    @Override
    public void revokeSession(String sessionId) {
    }

    @Override
    public void revokeAllForUser(String userId) {
    }

    @Override
    public boolean isRevoked(String sessionId, String userId, Instant issuedAt) {
        return false;
    }
}
