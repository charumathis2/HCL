package com.hcl.booksapi.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI booksApiDocumentation() {
        final String schemeName = "basicAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("Books Management API")
                        .description("Secured REST API for managing books, authors, and publishers. "
                                + "Uses HTTP Basic authentication backed by in-DB BCrypt users, "
                                + "URL-based and @PreAuthorize role checks (USER / ADMIN), "
                                + "and custom RFC 7807 401/403 JSON responses.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Books API Support")
                                .email("support@booksapi.com"))
                        .license(new License()
                                .name("MIT License")))
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(new Components()
                        .addSecuritySchemes(schemeName, new SecurityScheme()
                                .name(schemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")));
    }
}
