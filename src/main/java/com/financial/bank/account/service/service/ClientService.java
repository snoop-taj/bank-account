package com.financial.bank.account.service.service;


import com.financial.bank.account.service.config.AppProperties;
import com.financial.bank.account.service.model.Client;
import com.financial.bank.account.service.model.response.ClientSalaryAverageResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.sql.Column;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@Slf4j
@AllArgsConstructor
public class ClientService {
  private AppProperties properties;
  private SparkService sparkService;

  public Mono<ClientSalaryAverageResponse> calculateSalaryAverage() {
    return sparkService
        .readJson(Encoders.bean(Client.class), properties.getHdfsUrl()
            .concat(properties.getFilePath()
                .concat(properties.getFileName())))
        .map(s -> {
          log.info("show first");
          s = handleCorruptRows(s);
          s.unpersist();

          var ctx = sparkService.context();
          var doubleAccum = ctx.doubleAccumulator();
          var client = s.collectAsList();
          client.forEach(x -> doubleAccum.add(x.getSalary()));
          return ClientSalaryAverageResponse.builder().salaryAverage(doubleAccum.avg()).build();
        })
        .doOnNext(x -> log.info("Average clients salary {}", x.getSalaryAverage()));
  }

  private Dataset<Client> handleCorruptRows(Dataset<Client> row) {
    var col = new Column("corruptRecord");
    var cachedRow = row.cache();
    var corruptedRows = cachedRow.filter(col.isNotNull());
    if (corruptedRows.count() > 0) {
      cachedRow.show();
      log.error("Corrupted source in file name {} with row count {} ", properties.getFilePath(), corruptedRows.count());
      corruptedRows.write()
          .option("header", "true")
          .json(properties.getHdfsUrl().concat(properties.getFilePath().concat(properties.getFileNameCorrupt())));
    }
    cachedRow.show();
    return cachedRow.filter(col.isNull());
  }

}
