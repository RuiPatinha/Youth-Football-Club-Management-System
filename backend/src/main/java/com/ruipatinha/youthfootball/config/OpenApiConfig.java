package com.ruipatinha.youthfootball.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

import org.springframework.context.annotation.Configuration;

/** API documentation at /swagger-ui.html. Click "Authorize" and paste a token from /api/auth/login. */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Youth Football Club Management System API",
        version = "v1",
        description = "REST API for managing a youth football academy"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
