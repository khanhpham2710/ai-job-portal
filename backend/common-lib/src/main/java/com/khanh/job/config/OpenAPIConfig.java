package com.khanh.job.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import java.util.ArrayList;
import java.util.List;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@AutoConfiguration
public class OpenAPIConfig {

    private final String applicationName;
    private final String apiDescription;
    private final String apiVersion;
    private final String serverUrl;
    private final String serverDescription;

    public OpenAPIConfig(
            @Value("${spring.application.name:Service}") String applicationName,
            @Value("${app.api.description:This is the REST API}") String apiDescription,
            @Value("${app.api.version:1.0.0}") String apiVersion,
            @Value("${app.api.server-url:}") String serverUrl,
            @Value("${app.api.server-description:API Gateway}") String serverDescription) {
        this.applicationName = applicationName;
        this.apiDescription = apiDescription;
        this.apiVersion = apiVersion;
        this.serverUrl = serverUrl;
        this.serverDescription = serverDescription;
    }

    @Bean
    @ConditionalOnMissingBean(OpenAPI.class)
    public OpenAPI serviceAPI() {
        OpenAPI openAPI = new OpenAPI()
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

        if (!serverUrl.isBlank()) {
            openAPI.servers(List.of(
                    new Server().url("/").description("Direct (no gateway)"),
                    new Server().url(serverUrl).description(serverDescription)));
        }
        return openAPI;
    }

    @Bean
    @ConditionalOnMissingBean(OpenApiCustomizer.class)
    public OpenApiCustomizer serverOrderCustomizer() {
        return openApi -> {
            List<Server> servers = new ArrayList<>();

            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            String prefix = attrs != null ? attrs.getRequest().getHeader("X-Gateway-Prefix") : null;

            Server direct = new Server().url("/").description("Direct (no gateway)");

            if (prefix != null && !prefix.isBlank()) {
                servers.add(new Server().url(prefix).description("API Gateway"));
                servers.add(direct);
            } else {
                servers.add(direct);
            }
            openApi.setServers(servers);
        };
    }
}
