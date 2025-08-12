package org.bounty.brain.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Documentation for Bounty Brain API")
                        .version("v1")
                        .description("An API for flashcards management")
                        .termsOfService("")
                        .license(new License()
                                .name("Apache 2.0")
                                .url("")
                        )

                );
    }
}
