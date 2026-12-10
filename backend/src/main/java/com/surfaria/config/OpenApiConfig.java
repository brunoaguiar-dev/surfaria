package com.surfaria.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiConfig {

    @Bean
    OpenAPI surfariaOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Surfaria")
                .version("v1")
                .description("Gestão e agendamento de aulas para escola de surf."));
    }
}
