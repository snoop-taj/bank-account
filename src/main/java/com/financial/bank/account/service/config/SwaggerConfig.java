package com.financial.bank.account.service.config;

import javax.servlet.http.HttpServletRequest;

import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import org.springdoc.core.GroupedOpenApi;
import org.springdoc.core.SwaggerUiConfigParameters;
import org.springdoc.core.SwaggerUiConfigProperties;
import org.springdoc.core.SwaggerUiOAuthProperties;
import org.springdoc.core.customizers.OpenApiCustomiser;
import org.springdoc.webflux.ui.SwaggerIndexPageTransformer;
import org.springdoc.webflux.ui.SwaggerIndexTransformer;
import org.springdoc.webflux.ui.SwaggerWelcomeCommon;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.reactive.resource.ResourceTransformerChain;
import org.springframework.web.servlet.resource.TransformedResource;

/**
 * Sweagger api configuration.
 */
@Configuration
public class SwaggerConfig {

    private static final String X_CORRELATION_ID = "X-Correlation-Id";

    /**
     * Group admin path.
     */
    @Bean
    public GroupedOpenApi groupedAllApi() {
        return GroupedOpenApi.builder()
                .group("Api")
                .pathsToMatch("/v1/**")
                .addOpenApiCustomiser(getOpenApiCustomiser())
                .build();
    }

    /**
     * Customise open api.
     */
    @Bean
    public OpenApiCustomiser getOpenApiCustomiser() {
        return openApi -> openApi.getPaths().values().stream().flatMap(pathItem ->
                        pathItem.readOperations().stream())
                .forEach(operation -> operation.addParametersItem(new Parameter().name(X_CORRELATION_ID).in("header")
                        .schema(new StringSchema().example("5eb243d8-200e-46f2-a8e5-9f913a72f649")).required(true)));
    }
}