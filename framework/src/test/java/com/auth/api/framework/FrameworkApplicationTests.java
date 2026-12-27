package com.auth.api.framework;

import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.framework.auth.adapter.port.out.blacklist.NoOpAccessTokenBlacklistAdapter;
import com.auth.api.framework.auth.adapter.port.out.blacklist.RedisAccessTokenBlacklistAdapter;
import com.auth.api.framework.support.TestcontainersConfiguration;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class FrameworkApplicationTests {

    @Nested
    @SpringBootTest(properties = "BLACK_LIST_ENABLED=true")
    @Import(TestcontainersConfiguration.class)
    class BlacklistEnabled {

        @Autowired
        AccessTokenBlacklistPort blacklist;

        @Test
        void usesTheRedisBlacklist() {
            assertInstanceOf(RedisAccessTokenBlacklistAdapter.class, blacklist);
        }
    }

    @Nested
    @SpringBootTest(properties = "BLACK_LIST_ENABLED=false")
    @Import(TestcontainersConfiguration.class)
    class BlacklistDisabled {

        @Autowired
        AccessTokenBlacklistPort blacklist;

        @Test
        void usesTheNoOpBlacklist() {
            assertInstanceOf(NoOpAccessTokenBlacklistAdapter.class, blacklist);
        }
    }
}
