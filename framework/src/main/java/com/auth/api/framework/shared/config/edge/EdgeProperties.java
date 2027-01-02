package com.auth.api.framework.shared.config.edge;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param authSecret valor que a Cloudflare põe no header X-Edge-Auth de toda requisição (EDGE_AUTH_SECRET).
 *                   Prova que a requisição passou pela Cloudflare; só então o CF-Connecting-IP é confiável.
 *                   Vazio = desligado, o IP vem só da conexão.
 */
@ConfigurationProperties(prefix = "app.security.edge")
public record EdgeProperties(
        String authSecret
) {

    public boolean isEnabled() {
        return authSecret != null && !authSecret.isBlank();
    }
}
