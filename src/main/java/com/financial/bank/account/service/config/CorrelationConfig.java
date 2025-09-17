package com.financial.bank.account.service.config;

import static com.financial.bank.account.service.util.ErrorMessages.MISSING_CORRELATION_ID;

import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.WebFilter;

/**
 * Correlation Configuration.
 */
@Configuration
public class CorrelationConfig {

    private static final String X_CORRELATION_ID = "X-Correlation-Id";

    /**
     * Reactive Request Context Filter Bean.
     */
    @Bean
    public WebFilter contextRequestWebFilter() {
        return (exchange, chain) -> {
            final var request = exchange.getRequest();
            final var headers = request.getHeaders();
            final var correlationHeader = headers.get(X_CORRELATION_ID);

            final var isAppEndpoint = "/v1/".equals(exchange.getRequest().getPath().subPath(0, 3).value());
            final var isMissingCorrelationId = CollectionUtils.isEmpty(correlationHeader)
                    || StringUtils.isBlank(correlationHeader.get(0));

            if (isAppEndpoint && isMissingCorrelationId) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, MISSING_CORRELATION_ID);
            }
            return chain.filter(exchange);
        };
    }
}
