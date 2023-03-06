package com.aern.customerservice.configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfiguration {

    private static final String BASIC_AUTH_SCHEME = "basicAuth";
    private static final String BEARER_AUTH_SCHEME ="bearerAuth";

    private SecurityScheme createBasicAuthScheme() {
        return new SecurityScheme()
                .name(BASIC_AUTH_SCHEME)
                .type(SecurityScheme.Type.HTTP)
                .scheme("Basic");
    }

    private SecurityScheme createBearerAuthScheme() {
        return new SecurityScheme()
                .name(BEARER_AUTH_SCHEME)
                .type(SecurityScheme.Type.HTTP)
                .scheme("Bearer");
    }

    @Bean
    public OpenAPI customerServices() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes(BASIC_AUTH_SCHEME , createBasicAuthScheme())
                        .addSecuritySchemes(BEARER_AUTH_SCHEME ,createBearerAuthScheme()))
                .addSecurityItem(new SecurityRequirement().addList(BASIC_AUTH_SCHEME,BEARER_AUTH_SCHEME))
                .info(new Info().title("Customer Service API")
                        .description("Customer management services application")
                        .version("v0.0.1")
                        .license(new License().name("Aern 1.0").url("https://aern.money/")));
    }
}
