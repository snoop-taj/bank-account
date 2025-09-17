package com.financial.bank.account.service.router;

import com.financial.bank.account.service.handler.reactor.FileHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.web.reactive.function.server.RequestPredicates.PUT;
import static org.springframework.web.reactive.function.server.RequestPredicates.accept;
import static org.springframework.web.reactive.function.server.RequestPredicates.contentType;

/**
 * Router for Test API.
 */
@Configuration
public class FileApiRouter {
    private static final String FILE_END_POINT_TAG = "File End Point";

    /**
     * Api route for files
     */
    @Bean
    @RouterOperation(operation = @Operation(operationId = "Files",
            summary = "File Upload", tags = {FILE_END_POINT_TAG},
            responses = {
                    @ApiResponse(responseCode = "204", description = "successful operation")
            }))
    public RouterFunction<ServerResponse> create(
            final FileHandler fileHandler) {
        return RouterFunctions
            .route(PUT("/v1/file/create")
            .and(accept(APPLICATION_JSON)).and(contentType(MediaType.MULTIPART_FORM_DATA)), fileHandler::uploadFile);
    }
}
