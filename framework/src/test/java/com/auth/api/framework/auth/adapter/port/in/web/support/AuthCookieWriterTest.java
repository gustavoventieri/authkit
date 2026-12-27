package com.auth.api.framework.auth.adapter.port.in.web.support;

import com.auth.api.core.auth.application.dto.response.AuthResponse;
import com.auth.api.core.auth.domain.TokenPolicy;
import com.auth.api.framework.auth.utils.jwt.JwtProperties;
import com.auth.api.framework.shared.config.security.CookieProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AuthCookieWriterTest {

    private final JwtProperties jwt = new JwtProperties(null, null, null, "issuer", Duration.ofMinutes(5));
    private final TokenPolicy policy = new TokenPolicy(Duration.ofDays(30), Duration.ofMinutes(5), 5, Duration.ofMinutes(10), Duration.ofSeconds(60));

    @Test
    void cookiesAreHostOnlyWithoutADomain() {
        List<String> cookies = write(new CookieProperties(""));

        assertEquals(2, cookies.size());
        cookies.forEach(cookie -> {
            assertFalse(cookie.contains("Domain="));
            assertTrue(cookie.contains("HttpOnly"));
            assertTrue(cookie.contains("SameSite=Strict"));
        });
    }

    @Test
    void cookiesUseTheConfiguredDomain() {
        write(new CookieProperties("example.com")).forEach(cookie -> assertTrue(cookie.contains("Domain=example.com")));
    }

    private List<String> write(CookieProperties properties) {
        MockHttpServletResponse response = new MockHttpServletResponse();
        new AuthCookieWriter(jwt, policy, properties).addAuthCookies(response, new AuthResponse("access", "refresh"));
        return response.getHeaders("Set-Cookie");
    }
}
