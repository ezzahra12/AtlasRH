package com.atlasrh.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI infosApiAtlasrh() {
        return new OpenAPI().info(new Info()
                .title("API AtlasRH")
                .description(
                        "API de gestion des ressources humaines : départements, "
                                + "employés, contrats, types de congés et demandes "
                                + "de congés (US4, US5, US6).")
                .version("1.0.0"));
    }
}
