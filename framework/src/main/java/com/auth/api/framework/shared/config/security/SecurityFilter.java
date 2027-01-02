package com.auth.api.framework.shared.config.security;

import com.auth.api.core.auth.application.port.in.accessToken.AuthenticateAccessTokenUseCase;
import com.auth.api.core.shared.exception.ServiceUnavailableException;
import com.auth.api.framework.shared.handler.GlobalExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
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
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

@Slf4j
@Component
public class SecurityFilter extends OncePerRequestFilter {

    /** O front reconhece essa mensagem e leva a pessoa para a troca de senha. */
    public static final String PASSWORD_CHANGE_REQUIRED = "Password change required";

    private final AuthenticateAccessTokenUseCase authenticateAccessTokenUseCase;
    private final GlobalExceptionHandler errorWriter;

    public SecurityFilter(
            AuthenticateAccessTokenUseCase authenticateAccessTokenUseCase,
            GlobalExceptionHandler errorWriter
    ) {
        this.authenticateAccessTokenUseCase = authenticateAccessTokenUseCase;
        this.errorWriter = errorWriter;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        // Token inválido ou revogado segue sem autenticação: o entry point responde 401
        Optional<AccessTokenClaims> claims;
        try {
            claims = authenticateAccessTokenUseCase.execute(getAccessToken(request));
            claims.ifPresent(SecurityFilter::authenticate);
        } catch (ServiceUnavailableException ex) {
            // Fail-closed: sem conseguir consultar a blacklist, a requisição não passa
            log.error("Access token blacklist unavailable on {}", request.getRequestURI(), ex);
            errorWriter.writeError(
                    response,
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Service temporarily unavailable. Try again later",
                    request.getRequestURI()
            );
            return;
        }

        // Senha temporária: até ser trocada, só /me e a troca de senha respondem
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (claims.map(AccessTokenClaims::passwordChangeRequired).orElse(false)
                && !SecurityEndpoints.isAllowedDuringPasswordChange(request.getMethod(), path)) {
            errorWriter.writeError(response, HttpStatus.FORBIDDEN, PASSWORD_CHANGE_REQUIRED, request.getRequestURI());
            return;
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        return SecurityEndpoints.isPublic(path);
    }


    private static void authenticate(AccessTokenClaims claims) {
        // ROLE_<role> para o @RequiredRole e PERMISSION_<permission> para checagens por permission
        Collection<SimpleGrantedAuthority> grantedRoles = new ArrayList<>();
        grantedRoles.add(new SimpleGrantedAuthority("ROLE_" + claims.role()));
        claims.permissions().forEach(permission ->
                grantedRoles.add(new SimpleGrantedAuthority("PERMISSION_" + permission)));

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(claims.userId(), null, grantedRoles);
        // O principal continua sendo o userId; o sid vai nos details para quem precisa da sessão atual
        authentication.setDetails(claims.sessionId());

        SecurityContextHolder.getContext().setAuthentication(authentication);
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
