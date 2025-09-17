package com.financial.bank.account.service.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.codec.Encoder;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.cloud.openfeign.support.SpringEncoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Feign Configuration.
 */
@Configuration
@AllArgsConstructor
public class FeignConfig {

  private final ObjectFactory<HttpMessageConverters> messageConverters;
  private final ObjectMapper objectMapper;

  @Bean
  public Encoder feignFormEncoder () {
    return new MyFormEncoder(objectMapper, new SpringEncoder(messageConverters));

  }
}