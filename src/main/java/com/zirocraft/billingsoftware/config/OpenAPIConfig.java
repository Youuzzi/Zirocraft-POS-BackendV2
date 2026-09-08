package com.zirocraft.billingsoftware.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

/**
 * PHASE 5: OpenAPI Configuration for Swagger Documentation
 * - Defines API metadata (title, version, description)
 * - Configures JWT security scheme
 * - Sets up API servers and contact information
 */
@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "JWT authentication token (obtained from /login endpoint)",
        in = SecuritySchemeIn.HEADER
)
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        // PHASE 5: API metadata
        Info info = new Info()
                .title("ZiroPOS v9.0 - Zirocraft Omni-Platform")
                .version("1.0.0")
                .description("Enterprise Point-of-Sale System with Multi-Tenant Architecture, " +
                        "Real-time Inventory Tracking, Advanced Business Analytics, " +
                        "and Integrated Kitchen Display System")
                .contact(new Contact()
                        .name("Zirocraft Studio")
                        .url("https://zirocraft.io")
                        .email("support@zirocraft.io"))
                .license(new License()
                        .name("Proprietary - Zirocraft Engine")
                        .url("https://zirocraft.io/license"));

        // PHASE 5: API servers
        Server prodServer = new Server()
                .url("/api/v1.0")
                .description("Production API");

        Server devServer = new Server()
                .url("http://localhost:8080/api/v1.0")
                .description("Development API");

        // PHASE 5: Security requirement (JWT)
        SecurityRequirement securityRequirement = new SecurityRequirement()
                .addList("bearerAuth");

        return new OpenAPI()
                .info(info)
                .servers(Arrays.asList(prodServer, devServer))
                .addSecurityItem(securityRequirement);
    }
}