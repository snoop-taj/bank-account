package com.financial.bank.account.service.config;

import brave.baggage.BaggageField;
import brave.baggage.BaggagePropagation;
import brave.baggage.BaggagePropagationConfig;
import brave.baggage.CorrelationScopeConfig;
import brave.baggage.CorrelationScopeCustomizer;
import brave.propagation.B3Propagation;
import brave.propagation.Propagation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Sleuth Configuration.
 */
@Configuration
public class SleuthConfig {

    public static final BaggageField CORRELATION_BAGGAGE = BaggageField.create("x-correlation-id");

    /**
     * Add and extra baggage for correlation id.
     */
    @Bean
    public Propagation.Factory correlationIdPropagationFactory() {
        return BaggagePropagation.newFactoryBuilder(B3Propagation.FACTORY)
                .add(BaggagePropagationConfig.SingleBaggageField.newBuilder(CORRELATION_BAGGAGE)
                        .addKeyName("x-correlation-id")
                        .build())
                .build();
    }

    /**
     * Flush correlation baggage to be part of the first span.
     */
    @Bean
    public CorrelationScopeCustomizer flushToMdcOnUpdate() {
        return b -> b.add(
                CorrelationScopeConfig.SingleCorrelationField.newBuilder(
                        CORRELATION_BAGGAGE).flushOnUpdate().build()
        );
    }
}
