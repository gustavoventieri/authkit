package com.auth.api.framework.shared.config.security;

import com.auth.api.framework.shared.handler.GlobalExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final SecurityFilter securityFilter;
    private final GlobalExceptionHandler globalExceptionHandler;
    private final CookieProperties cookieProperties;

    public SecurityConfig(
            SecurityFilter securityFilter,
            GlobalExceptionHandler globalExceptionHandler,
            CookieProperties cookieProperties
    ) {
        this.securityFilter = securityFilter;
        this.globalExceptionHandler = globalExceptionHandler;
        this.cookieProperties = cookieProperties;
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        return http
                .cors(Customizer.withDefaults())
                // spa(): cookie XSRF-TOKEN legível pelo JS + aceita o valor cru do cookie no header
                // X-XSRF-TOKEN (padrão do axios/Angular). Sem isso, o handler XOR padrão do
                // Spring Security 6+ recusava o header e todo POST/DELETE autenticado dava 403.
                .csrf(csrf -> csrf
                        .spa()
                        .csrfTokenRepository(csrfTokenRepository())
                        .ignoringRequestMatchers(
                                SecurityEndpoints.CSRF_IGNORED_ENDPOINTS
                        )
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                SecurityEndpoints.PUBLIC_ENDPOINTS
                        )
                        .permitAll()
                        .anyRequest()
                        .authenticated()
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(globalExceptionHandler)
                        .accessDeniedHandler(globalExceptionHandler)
                )
                .addFilterBefore(
                        securityFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
                .build();
    }

    /**
     * O mesmo repositório que o spa() usa, mas com Path=/ (o padrão seria o context path /api/v1, que
     * o JS do front não consegue ler) e com o domínio de COOKIE_DOMAIN para front e API em subdomínios.
     */
    private CookieCsrfTokenRepository csrfTokenRepository() {
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookieCustomizer(cookie -> {
            cookie.path("/");
            if (cookieProperties.hasDomain()) {
                cookie.domain(cookieProperties.domain());
            }
        });
        return repository;
    }
}
