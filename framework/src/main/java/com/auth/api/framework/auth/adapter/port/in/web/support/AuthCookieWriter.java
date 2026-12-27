package com.auth.api.framework.auth.adapter.port.in.web.support;

import com.auth.api.core.auth.application.dto.response.AuthResponse;
import com.auth.api.core.auth.domain.TokenPolicy;
import com.auth.api.framework.auth.utils.jwt.JwtProperties;
import com.auth.api.framework.shared.config.security.CookieProperties;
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
    private final CookieProperties cookieProperties;

    public AuthCookieWriter(JwtProperties jwtProperties, TokenPolicy tokenPolicy, CookieProperties cookieProperties) {
        this.jwtProperties = jwtProperties;
        this.tokenPolicy = tokenPolicy;
        this.cookieProperties = cookieProperties;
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

    private String cookie(String name, String value, Duration maxAge) {
        ResponseCookie.ResponseCookieBuilder cookie = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(maxAge);

        if (cookieProperties.hasDomain()) {
            cookie.domain(cookieProperties.domain());
        }
        return cookie.build().toString();
    }
}
