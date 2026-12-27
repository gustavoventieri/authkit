package com.auth.api.framework.shared.config.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param domain domínio dos cookies de sessão e do XSRF-TOKEN (COOKIE_DOMAIN). Vazio = só o host da API;
 *               com front e API em subdomínios (app.example.com / api.example.com), use "example.com".
 */
@ConfigurationProperties(prefix = "app.security.cookies")
public record CookieProperties(
        String domain
) {

    public boolean hasDomain() {
        return domain != null && !domain.isBlank();
    }
}
