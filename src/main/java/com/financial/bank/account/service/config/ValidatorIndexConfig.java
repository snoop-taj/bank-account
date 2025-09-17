package com.financial.bank.account.service.config;

import io.envoyproxy.pgv.ReflectiveValidatorIndex;
import io.envoyproxy.pgv.ValidatorIndex;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ValidatorIndexConfig Configuration.
 */
@Configuration
public class ValidatorIndexConfig {

  @Bean
  public ValidatorIndex buildReflectiveValidator() {
    return new ReflectiveValidatorIndex();
  }
}
