package com.financial.bank.account.service.handler.reactor;

import com.financial.bank.account.service.exception.ExceptionUtil;
import com.financial.bank.account.service.model.response.ClientSalaryAverageResponse;
import com.financial.bank.account.service.service.ClientService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.http.MediaType.APPLICATION_JSON;

@Component
@AllArgsConstructor
public class BankAccountReactorHandler {
  private ClientService service;

  public Mono<ServerResponse> average(final ServerRequest request) {
    return ServerResponse.ok().contentType(APPLICATION_JSON)
        .body(service.calculateSalaryAverage().onErrorMap(ExceptionUtil::responseException),
            ClientSalaryAverageResponse.class);
//    return ServerResponse.noContent().build();
  }

}
