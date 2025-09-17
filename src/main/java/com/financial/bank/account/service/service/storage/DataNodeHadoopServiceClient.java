package com.financial.bank.account.service.service.storage;

import java.util.Map;

import com.financial.bank.account.service.config.FeignConfig;
import com.financial.bank.account.service.service.storage.DataNodeHadoopServiceClient.MyClientConfiguration;
import feign.Headers;
import feign.Param;
import feign.QueryMap;
import feign.RequestLine;
import org.springframework.cloud.openfeign.support.JsonFormWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.http.codec.multipart.Part;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import reactivefeign.spring.config.ReactiveFeignClient;
import reactor.core.publisher.Mono;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

@ReactiveFeignClient(name = "DataNodeHadoopServiceClient", configuration = {FeignConfig.class, MyClientConfiguration.class})
public interface DataNodeHadoopServiceClient {
  @RequestLine("PUT /webhdfs/v1/{path}?{query}")
  @RequestMapping(consumes = MULTIPART_FORM_DATA_VALUE)
  @Headers({"Content-Type: " + MULTIPART_FORM_DATA_VALUE, "Accept: " + APPLICATION_JSON_VALUE})
  Mono<Void> upload(@Param("path") String path, @QueryMap Map<String, String> query, @RequestPart Part file);

  class MyClientConfiguration {

    @Bean
    JsonFormWriter jsonFormWriter() {
      return new JsonFormWriter();
    }
  }
}


