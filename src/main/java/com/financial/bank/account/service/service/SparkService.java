package com.financial.bank.account.service.service;

import com.financial.bank.account.service.model.Client;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoder;
import org.apache.spark.sql.SparkSession;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@Slf4j
@AllArgsConstructor
public class SparkService {

  private final SparkSession session;

  public Mono<Dataset<Client>> readJson(Encoder<Client> encoders, String path) {
    log.info("Read data of source");

    return Mono.just(session.read()
        .option("header", "true")
        .option("mode", "PERMISSIVE")
        .option("columnNameOfCorruptRecord", "corruptRecord")
        .option("encoding", "UTF-8")
        .json(path)
        .as(encoders));
  }

  public SparkContext context() {
    return session.sparkContext();
  }
}
