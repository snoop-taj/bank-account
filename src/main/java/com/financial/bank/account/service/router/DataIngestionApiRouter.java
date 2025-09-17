package com.financial.bank.account.service.router;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.accept;
import static org.springframework.web.reactive.function.server.RequestPredicates.contentType;

import com.financial.bank.account.service.handler.reactor.BankAccountReactorHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

/**
 * Router for Test API.
 */
@Configuration
public class DataIngestionApiRouter {
    private static final String CLIENT_END_POINT_TAG = "Clients End Point";

    /**
     * Api route for clients
     */
    @Bean
    @RouterOperation(operation = @Operation(operationId = "Clients",
            summary = "Client Average Salary Ingestion", tags = {CLIENT_END_POINT_TAG},
            responses = {
                    @ApiResponse(responseCode = "204", description = "successful operation")
            }))
    public RouterFunction<ServerResponse> average(
            final BankAccountReactorHandler bankAccountReactorHandler) {
        return RouterFunctions
            .route(GET("/v1/client/salary/average")
            .and(accept(APPLICATION_JSON)), bankAccountReactorHandler::average);
    }
}
