package com.petconnect.lostandfound.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Configures Swagger UI with a JWT Bearer security scheme so that protected
 * endpoints can be tested directly from the browser.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title       = "PetConnect – Lost & Found Service",
                version     = "1.0",
                description = "REST API for managing lost and found animal reports"
        )
)
@SecurityScheme(
        name   = "bearerAuth",
        type   = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}
