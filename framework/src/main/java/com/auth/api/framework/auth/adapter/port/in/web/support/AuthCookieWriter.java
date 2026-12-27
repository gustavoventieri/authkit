package com.auth.api.framework.auth.adapter.port.in.web.support;

import com.auth.api.core.auth.application.dto.response.AuthResponse;
import com.auth.api.core.auth.domain.TokenPolicy;
import com.auth.api.framework.auth.utils.jwt.JwtProperties;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class AuthCookieWriter {

    public static final String ACCESS_TOKEN_NAME = "access_token";
    public static final String REFRESH_TOKEN_NAME = "refresh_token";

    private final JwtProperties jwtProperties;
    private final TokenPolicy tokenPolicy;

    public AuthCookieWriter(JwtProperties jwtProperties, TokenPolicy tokenPolicy) {
        this.jwtProperties = jwtProperties;
        this.tokenPolicy = tokenPolicy;
    }

    // Os cookies vivem exatamente o mesmo tempo que os tokens que carregam
    public void addAuthCookies(HttpServletResponse response, AuthResponse authResponse) {
        response.addHeader("Set-Cookie", cookie(ACCESS_TOKEN_NAME, authResponse.accessToken(), jwtProperties.expiration()));
        response.addHeader("Set-Cookie", cookie(REFRESH_TOKEN_NAME, authResponse.refreshToken(), tokenPolicy.sessionTtl()));
    }

    public void clearAuthCookies(HttpServletResponse response) {
        response.addHeader("Set-Cookie", cookie(ACCESS_TOKEN_NAME, "", Duration.ZERO));
        response.addHeader("Set-Cookie", cookie(REFRESH_TOKEN_NAME, "", Duration.ZERO));
    }

    private static String cookie(String name, String value, Duration maxAge) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(maxAge)
                .build()
                .toString();
    }
}
