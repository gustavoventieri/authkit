package com.auth.api.framework.shared.config.security;

import com.auth.api.core.auth.application.port.in.accessToken.VerifyAccessTokenUseCase;
import com.auth.api.core.auth.domain.AccessTokenClaims;
import com.auth.api.framework.auth.adapter.port.in.web.support.AuthCookieWriter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    private final VerifyAccessTokenUseCase verifyAccessTokenUseCase;

    public SecurityFilter(VerifyAccessTokenUseCase verifyAccessTokenUseCase) {
        this.verifyAccessTokenUseCase = verifyAccessTokenUseCase;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // Uma única verificação do JWT; token inválido segue sem autenticação (401 no entry point)
        verifyAccessTokenUseCase.execute(getAccessToken(request))
                .ifPresent(SecurityFilter::authenticate);

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        return SecurityEndpoints.isPublic(path);
    }


    private static void authenticate(AccessTokenClaims claims) {
        Collection<SimpleGrantedAuthority> grantedRoles =
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + claims.role().name()));

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(claims.userId(), null, grantedRoles)
        );
    }

    private String getAccessToken(HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (AuthCookieWriter.ACCESS_TOKEN_NAME.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }

        return null;
    }
}
