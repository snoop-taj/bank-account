package com.financial.bank.account.service.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
public class AppProperties {

  @Value("${spark.master-uri}")
  private String masterUri;

  @Value("${spark.application-name}")
  private String appName;

  @Value("${spark.file-path}")
  private String filePath;

  @Value("${spark.hdfs-url}")
  private String hdfsUrl;

  @Value("${spark.file-name}")
  private String fileName;

  @Value("${spark.file-name-corrupt}")
  private String fileNameCorrupt;

}
