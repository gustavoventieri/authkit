package com.auth.api.framework.auth.adapter.port.out.blacklist;

import com.auth.api.core.shared.exception.ServiceUnavailableException;
import com.auth.api.framework.auth.utils.jwt.JwtProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class RedisAccessTokenBlacklistAdapterTest {

    private static final Duration TTL = Duration.ofSeconds(2);

    @Container
    static final GenericContainer<?> REDIS = new GenericContainer<>(DockerImageName.parse("redis:8-alpine"))
            .withExposedPorts(6379);

    private LettuceConnectionFactory connectionFactory;
    private StringRedisTemplate redis;
    private RedisAccessTokenBlacklistAdapter adapter;

    @BeforeEach
    void setUp() {
        connectionFactory = connectTo(REDIS.getHost(), REDIS.getMappedPort(6379));
        redis = new StringRedisTemplate(connectionFactory);
        redis.getRequiredConnectionFactory().getConnection().serverCommands().flushAll();
        adapter = new RedisAccessTokenBlacklistAdapter(redis, jwtProperties(TTL));
    }

    @AfterEach
    void tearDown() {
        connectionFactory.destroy();
    }

    @Test
    void revokingASessionOnlyAffectsThatSession() {
        Instant issuedAt = Instant.now().minusSeconds(30);

        adapter.revokeSession("session-1");

        assertTrue(adapter.isRevoked("session-1", "user-1", issuedAt));
        assertFalse(adapter.isRevoked("session-2", "user-1", issuedAt));
    }

    @Test
    void revokingAllSessionsRejectsTokensIssuedUpToThatMoment() {
        Instant before = Instant.now().minusSeconds(30);

        adapter.revokeAllForUser("user-1");

        assertTrue(adapter.isRevoked("any-session", "user-1", before));
        // iat tem precisão de segundos: o mesmo segundo da revogação também é rejeitado
        assertTrue(adapter.isRevoked("any-session", "user-1", Instant.now()));
        assertFalse(adapter.isRevoked("any-session", "user-1", Instant.now().plusSeconds(5)));
        assertFalse(adapter.isRevoked("any-session", "user-2", before));
    }

    @Test
    void entriesExpireWithTheAccessTokenLifetime() {
        adapter.revokeSession("session-1");
        adapter.revokeAllForUser("user-1");

        Long sessionTtl = redis.getExpire(RedisAccessTokenBlacklistAdapter.SESSION_KEY_PREFIX + "session-1");
        Long userTtl = redis.getExpire(RedisAccessTokenBlacklistAdapter.USER_KEY_PREFIX + "user-1");

        assertNotNull(sessionTtl);
        assertNotNull(userTtl);
        assertTrue(sessionTtl > 0 && sessionTtl <= TTL.toSeconds(), "session ttl was " + sessionTtl);
        assertTrue(userTtl > 0 && userTtl <= TTL.toSeconds(), "user ttl was " + userTtl);
    }

    @Test
    void failsClosedWhenRedisIsUnreachable() {
        LettuceConnectionFactory unreachable = connectTo("localhost", 1);
        try {
            RedisAccessTokenBlacklistAdapter broken =
                    new RedisAccessTokenBlacklistAdapter(new StringRedisTemplate(unreachable), jwtProperties(TTL));

            assertThrows(ServiceUnavailableException.class,
                    () -> broken.isRevoked("session-1", "user-1", Instant.now()));
            assertThrows(ServiceUnavailableException.class, () -> broken.revokeSession("session-1"));
            assertThrows(ServiceUnavailableException.class, () -> broken.revokeAllForUser("user-1"));
        } finally {
            unreachable.destroy();
        }
    }

    private static LettuceConnectionFactory connectTo(String host, int port) {
        LettuceConnectionFactory factory = new LettuceConnectionFactory(
                new RedisStandaloneConfiguration(host, port),
                LettuceClientConfiguration.builder().commandTimeout(Duration.ofSeconds(1)).build()
        );
        factory.afterPropertiesSet();
        factory.start();
        return factory;
    }

    private static JwtProperties jwtProperties(Duration expiration) {
        return new JwtProperties(null, null, null, "test-issuer", expiration);
    }
}
