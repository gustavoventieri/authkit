package com.auth.api.framework.shared.config.security;

import com.auth.api.core.auth.application.port.in.accessToken.AuthenticateAccessTokenUseCase;
import com.auth.api.core.auth.domain.AccessTokenClaims;
import com.auth.api.core.shared.exception.ServiceUnavailableException;
import com.auth.api.framework.auth.adapter.port.in.web.support.AuthCookieWriter;
import com.auth.api.framework.shared.handler.GlobalExceptionHandler;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SecurityFilterTest {

    private static final String CONTEXT_PATH = "/api/v1";
    private static final String PROTECTED_PATH = "/sessions/revoke/session-1";

    private AuthenticateAccessTokenUseCase authenticate;
    private SecurityFilter filter;

    @BeforeEach
    void setUp() {
        authenticate = mock(AuthenticateAccessTokenUseCase.class);
        filter = new SecurityFilter(authenticate, new GlobalExceptionHandler(JsonMapper.builder().build()));
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void validTokenAuthenticatesTheRequest() throws Exception {
        when(authenticate.execute("token")).thenReturn(Optional.of(
                new AccessTokenClaims("user-1", "ADMIN", java.util.List.of("arts"), "session-1", Instant.now(), false)
        ));
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(requestWithToken("token"), new MockHttpServletResponse(), chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("user-1", auth.getName());
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())));
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> "PERMISSION_arts".equals(a.getAuthority())));
        assertEquals("session-1", auth.getDetails(), "the current session id goes in the details");
        assertNotNull(chain.getRequest(), "the chain must continue");
    }

    @Test
    void revokedOrInvalidTokenContinuesUnauthenticated() throws Exception {
        // Vazio cobre token revogado, sem sid, expirado ou com assinatura inválida
        when(authenticate.execute("revoked")).thenReturn(Optional.empty());
        MockFilterChain chain = new MockFilterChain();
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(requestWithToken("revoked"), response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(chain.getRequest(), "the entry point answers 401 further down the chain");
        assertEquals(200, response.getStatus(), "the filter itself writes nothing");
    }

    @Test
    void blacklistUnavailableAnswers503AndStopsTheChain() throws Exception {
        when(authenticate.execute("token")).thenThrow(new ServiceUnavailableException("down", null));
        MockFilterChain chain = new MockFilterChain();
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(requestWithToken("token"), response, chain);

        assertEquals(503, response.getStatus());
        assertTrue(response.getContentType().startsWith("application/json"));
        assertTrue(response.getContentAsString().contains("\"status\":503"));
        assertTrue(response.getContentAsString().contains(CONTEXT_PATH + PROTECTED_PATH));
        assertNull(chain.getRequest(), "the request must not reach the controller");
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void publicEndpointsSkipTheCheck() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", CONTEXT_PATH + "/auth/sign-in");
        request.setContextPath(CONTEXT_PATH);
        request.setCookies(new Cookie(AuthCookieWriter.ACCESS_TOKEN_NAME, "token"));

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        verifyNoInteractions(authenticate);
    }

    private static MockHttpServletRequest requestWithToken(String token) {
        MockHttpServletRequest request = new MockHttpServletRequest("DELETE", CONTEXT_PATH + PROTECTED_PATH);
        request.setContextPath(CONTEXT_PATH);
        request.setCookies(new Cookie(AuthCookieWriter.ACCESS_TOKEN_NAME, token));
        return request;
    }
}
