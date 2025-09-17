package com.financial.bank.account.service.service.storage;

import com.financial.bank.account.service.model.DataNode;
import feign.Param;
import feign.RequestLine;
import reactivefeign.spring.config.ReactiveFeignClient;
import reactor.core.publisher.Mono;

@ReactiveFeignClient(name = "NameNodeHadoopServiceClient")
public interface NameNodeHadoopServiceClient {

  @RequestLine("PUT /webhdfs/v1/{path}?op=CREATE&noredirect=true")
  Mono<DataNode> createPath(@Param("path") String path);
}
