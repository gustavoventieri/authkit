package com.auth.api.framework.auth.adapter.port.out.blacklist;

import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.shared.exception.ServiceUnavailableException;
import com.auth.api.framework.auth.utils.jwt.JwtProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.function.Supplier;

/**
 * Blacklist em Redis. Toda chave vive o mesmo tempo que um access token (JWT_EXPIRATION_TIME):
 * depois disso, qualquer token afetado já expirou sozinho e a entrada pode sumir.
 *
 * <ul>
 *     <li>{@code blacklist:session:{sid}} — a sessão foi revogada (logout, revogação de sessão).</li>
 *     <li>{@code blacklist:user:{userId}} — epoch em segundos da última revogação de todas as sessões;
 *     tokens com {@code iat} até esse instante são rejeitados.</li>
 * </ul>
 *
 * Falha fechado: qualquer erro do Redis vira {@link ServiceUnavailableException}.
 */
@Component
@ConditionalOnProperty(name = "app.security.blacklist.enabled", havingValue = "true")
public class RedisAccessTokenBlacklistAdapter implements AccessTokenBlacklistPort {

    static final String SESSION_KEY_PREFIX = "blacklist:session:";
    static final String USER_KEY_PREFIX = "blacklist:user:";
    private static final String REVOKED = "1";

    private final StringRedisTemplate redis;
    private final Duration ttl;

    public RedisAccessTokenBlacklistAdapter(StringRedisTemplate redis, JwtProperties jwtProperties) {
        this.redis = redis;
        this.ttl = jwtProperties.expiration();
    }

    @Override
    public void revokeSession(String sessionId) {
        call(() -> {
            redis.opsForValue().set(SESSION_KEY_PREFIX + sessionId, REVOKED, ttl);
            return null;
        });
    }

    @Override
    public void revokeAllForUser(String userId) {
        String revokedAt = String.valueOf(Instant.now().getEpochSecond());
        call(() -> {
            redis.opsForValue().set(USER_KEY_PREFIX + userId, revokedAt, ttl);
            return null;
        });
    }

    @Override
    public boolean isRevoked(String sessionId, String userId, Instant issuedAt) {
        // Uma ida ao Redis para as duas chaves
        List<String> values = call(() -> redis.opsForValue().multiGet(List.of(
                SESSION_KEY_PREFIX + sessionId,
                USER_KEY_PREFIX + userId
        )));

        if (values == null || values.size() != 2) {
            throw new ServiceUnavailableException("Access token blacklist returned an unexpected response", null);
        }

        if (values.get(0) != null) {
            return true;
        }

        // iat do JWT tem precisão de segundos: um token emitido no mesmo segundo da revogação
        // também é rejeitado (na dúvida, bloqueia).
        String userRevokedAt = values.get(1);
        return userRevokedAt != null && issuedAt.getEpochSecond() <= Long.parseLong(userRevokedAt);
    }

    private static <T> T call(Supplier<T> operation) {
        try {
            return operation.get();
        } catch (DataAccessException ex) {
            throw new ServiceUnavailableException("Access token blacklist is unavailable", ex);
        }
    }
}
