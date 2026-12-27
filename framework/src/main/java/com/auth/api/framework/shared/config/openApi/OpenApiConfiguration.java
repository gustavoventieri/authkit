package com.auth.api.framework.shared.config.openApi;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import com.auth.api.framework.auth.adapter.port.in.web.support.AuthCookieWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    /** Access token enviado no cookie httpOnly (o mesmo que o SecurityFilter lê). */
    public static final String ACCESS_TOKEN_COOKIE = "accessTokenCookie";

    /** Header do CSRF exigido nas rotas autenticadas que alteram estado. */
    public static final String CSRF_HEADER = "csrfHeader";

    @Bean
    public OpenAPI openApi(OpenApiProperties properties) {

        return new OpenAPI()
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        ACCESS_TOKEN_COOKIE,
                                        new SecurityScheme()
                                                .type(SecurityScheme.Type.APIKEY)
                                                .in(SecurityScheme.In.COOKIE)
                                                .name(AuthCookieWriter.ACCESS_TOKEN_NAME)
                                                .description("JWT access token, set as an httpOnly cookie on sign-in")
                                )
                                .addSecuritySchemes(
                                        CSRF_HEADER,
                                        new SecurityScheme()
                                                .type(SecurityScheme.Type.APIKEY)
                                                .in(SecurityScheme.In.HEADER)
                                                .name("X-XSRF-TOKEN")
                                                .description("Value of the XSRF-TOKEN cookie")
                                )
                )

                .info(new Info()
                        .title(properties.title())
                        .description(properties.title() + """
                                 built with Clean Architecture
                                and Hexagonal Architecture.
                                """)
                        .version("v1")
                        .contact(new Contact()
                                .name(properties.contactName())
                                .email(properties.contactEmail())
                                .url(properties.contactUrl()))
                        .license(new License()
                                .name("MIT")))

                .externalDocs(
                        new ExternalDocumentation()
                                .description("Project Repository")
                                .url(properties.repositoryUrl())
                );
    }
}
