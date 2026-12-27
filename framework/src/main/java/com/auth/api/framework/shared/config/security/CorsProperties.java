package com.auth.api.framework.shared.config.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/** @param allowedOrigins origens do front autorizadas a chamar a API com cookies (CORS_ALLOWED_ORIGINS). */
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(
        List<String> allowedOrigins
) {
}
