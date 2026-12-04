package com.grioteproject.platform.shared.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** One scheme is documented: the bearer access token returned by {@code POST /api/auth/login}. */
@Configuration
public class OpenApiConfig {

    private final String title;
    private final String version;
    private final String description;

    public OpenApiConfig(
            @Value("${app.swagger.title:Griote API}") String title,
            @Value("${app.swagger.version:1.0.0}") String version,
            @Value("${app.swagger.description:API de la plateforme Griote}") String description) {
        this.title = title;
        this.version = version;
        this.description = description;
    }

    @Bean
    OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info()
                        .title(title)
                        .version(version)
                        .description(description)
                        .contact(new Contact().name("Griote Project").url("https://griote-project.lescracks.com")))
                .addSecurityItem(new SecurityRequirement().addList("bearer"))
                .components(new Components().addSecuritySchemes("bearer", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Access token reçu à la connexion (POST /api/auth/login)")));
    }
}
