package com.financial.bank.account.service.handler.reactor;

import com.financial.bank.account.service.exception.ExceptionUtil;
import com.financial.bank.account.service.model.dto.UploadFileDto;
import com.financial.bank.account.service.service.storage.HadoopFileService;
import com.financial.bank.account.service.validation.RequestPayloadValidator;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
//import reactor.tools.agent.ReactorDebugAgent;


@Component
@AllArgsConstructor
@Slf4j
public class FileHandler {
  private static final String FILE_KEY = "file";
  private HadoopFileService service;
  private RequestPayloadValidator validator;
  public Mono<ServerResponse> uploadFile(final ServerRequest request) {
    return request
        .multipartData()
        .flatMap(x -> Mono.just(UploadFileDto.builder().file(x.get(FILE_KEY)).build()))
        .flatMap(x -> service.writeFile(x.getFile().get(0)))
//        .flatMap(x -> service.writeFile(x))
        .onErrorMap(ExceptionUtil::responseException)
        .then(Mono.defer(() -> ServerResponse.noContent().build()));
  }

}
