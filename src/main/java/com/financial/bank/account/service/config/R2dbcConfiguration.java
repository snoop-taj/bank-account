package com.financial.bank.account.service.config;

import io.r2dbc.spi.ConnectionFactory;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.r2dbc.config.AbstractR2dbcConfiguration;

/**
 * R2DBC configuration to register custom converters.
 */
@Configuration
public class R2dbcConfiguration extends AbstractR2dbcConfiguration {

    private final List<Converter<?, ?>> converters;

    @Autowired
    public R2dbcConfiguration(final List<Converter<?, ?>> converters) {
        this.converters = converters;
    }

    @Override
    public ConnectionFactory connectionFactory() {
        // Does not seem to be called, this is only there because of the AbstractR2dbcConfiguration interface.
        return null;
    }

    @Override
    protected List<Object> getCustomConverters() {
        return List.copyOf(converters);
    }

}
