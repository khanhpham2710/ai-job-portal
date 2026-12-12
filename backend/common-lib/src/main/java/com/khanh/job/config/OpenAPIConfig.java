package com.khanh.job.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class OpenAPIConfig {

    private final String applicationName;
    private final String apiDescription;
    private final String apiVersion;

    public OpenAPIConfig(
            @Value("${spring.application.name:Service}") String applicationName,
            @Value("${app.api.description:This is the REST API}") String apiDescription,
            @Value("${app.api.version:1.0.0}") String apiVersion) {
        this.applicationName = applicationName;
        this.apiDescription = apiDescription;
        this.apiVersion = apiVersion;
    }

    @Bean
    @ConditionalOnMissingBean(OpenAPI.class)
    public OpenAPI serviceAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(applicationName)
                        .description(apiDescription)
                        .version(apiVersion)
                        .license(new License().name("Apache 2.0")))
                .components(new Components()
                        .addSecuritySchemes(
                                "bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")))
                .security(List.of(new SecurityRequirement().addList("bearerAuth")));
    }
}
