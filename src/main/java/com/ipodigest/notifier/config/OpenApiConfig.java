package com.ipodigest.notifier.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("IPO Notifier API")
                        .version("1.0.0")
                        .description("Comprehensive IPO notification and analytics platform API - Developed by Basuki")
                        .contact(new Contact()
                                .name("Basuki")
                                .email("bsknath@gmail.com")
                                .url("https://github.com/basukinath"))
)
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Development server"),
                        new Server().url("https://api.iponotifier.com").description("Production server")
                ));
    }
}