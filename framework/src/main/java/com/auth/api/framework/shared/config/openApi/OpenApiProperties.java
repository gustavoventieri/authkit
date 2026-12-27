package com.auth.api.framework.shared.config.openApi;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Metadados exibidos na documentação da API (Scalar / OpenAPI).
 *
 * @param title         nome da API (APP_NAME)
 * @param contactName   responsável pela API (APP_CONTACT_NAME)
 * @param contactEmail  e-mail de contato (APP_CONTACT_EMAIL)
 * @param contactUrl    página do responsável (APP_CONTACT_URL)
 * @param repositoryUrl repositório do projeto (APP_REPOSITORY_URL)
 */
@ConfigurationProperties(prefix = "app.openapi")
public record OpenApiProperties(
        String title,
        String contactName,
        String contactEmail,
        String contactUrl,
        String repositoryUrl
) {
}
