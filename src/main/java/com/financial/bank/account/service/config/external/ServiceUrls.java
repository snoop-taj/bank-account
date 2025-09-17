package com.financial.bank.account.service.config.external;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "external.services.url.hadoop")
@Data
public class ServiceUrls {
  private String nameNodeServiceApi;
  private String dataNodeServiceApi;
}
