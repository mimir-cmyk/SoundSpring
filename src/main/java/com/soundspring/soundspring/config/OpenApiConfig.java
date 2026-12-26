package com.soundspring.soundspring.config;

import java.util.List;
import org.springdoc.core.customizers.OperationCustomizer;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OperationCustomizer localeHeader() {
        return (operation, handler) -> operation.addParametersItem(
                new io.swagger.v3.oas.models.parameters.Parameter()
                        .in("header").name("Accept-Language").required(false)
                        .description("Response language: ka (default) or en")
                        .schema(new io.swagger.v3.oas.models.media.StringSchema()
                                ._enum(List.of("ka", "en"))._default("ka")));
    }

    @Bean
    public OpenAPI soundSpringOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SoundSpring REST API")
                        .version("1.0")
                        .description("""
                                REST API for artists, albums, concerts, reviews and bookings.
                                Click 'Authorize' and enter your username and password
                                (HTTP Basic) to test protected endpoints.
                                Write operations on artists, albums and concerts
                                require the MAINTAINER role."""))
                .components(new Components()
                        .addSecuritySchemes("basicAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("basic")));
    }
}
