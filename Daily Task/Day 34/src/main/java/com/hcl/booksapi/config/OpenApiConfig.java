package com.hcl.booksapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI booksApiDocumentation() {

        return new OpenAPI()
                .info(new Info()
                        .title("Books Management API")
                        .description("REST API for managing books and authors. "
                                + "Supports CRUD operations, search, "
                                + "content negotiation, validation and "
                                + "partial updates.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Books API Support")
                                .email("support@booksapi.com"))
                        .license(new License()
                                .name("MIT License")));
    }
}
