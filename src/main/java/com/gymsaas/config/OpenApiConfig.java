package com.gymsaas.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 3 / Swagger configuration.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Gym Management SaaS API")
                        .description("Multi-tenant SaaS Gym Management System REST API.\n\n" +
                                "**Authentication:** Use the `POST /api/v1/auth/login` endpoint to obtain a JWT token, " +
                                "then click 'Authorize' and enter: `Bearer <your-token>`")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Gym SaaS Team")
                                .email("support@gymsaas.com"))
                        .license(new License().name("Proprietary")))
                .servers(List.of(
                        new Server().url("/").description("Current Server")
                ))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter JWT token obtained from /api/v1/auth/login")));
    }
}
