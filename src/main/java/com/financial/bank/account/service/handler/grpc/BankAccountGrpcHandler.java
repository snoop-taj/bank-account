package com.financial.bank.account.service.handler.grpc;

import javax.validation.ConstraintViolationException;
import javax.validation.Validator;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

import com.financial.bank.account.service.interceptors.LogGrpcInterceptor;
import com.financial.bank.account.service.mappers.BankAccountMapper;
import com.financial.bank.account.service.service.BankAccountService;
import com.grpc.bankService.CreateBankAccountRequest;
import com.grpc.bankService.CreateBankAccountResponse;
import com.grpc.bankService.DepositBalanceRequest;
import com.grpc.bankService.DepositBalanceResponse;
import com.grpc.bankService.GetAllByBalanceRequest;
import com.grpc.bankService.GetAllByBalanceResponse;
import com.grpc.bankService.GetAllByBalanceWithPaginationRequest;
import com.grpc.bankService.GetAllByBalanceWithPaginationResponse;
import com.grpc.bankService.GetBankAccountByIdRequest;
import com.grpc.bankService.GetBankAccountByIdResponse;
import com.grpc.bankService.ReactorBankAccountServiceGrpc;
import com.grpc.bankService.WithdrawBalanceRequest;
import com.grpc.bankService.WithdrawBalanceResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.cloud.sleuth.Tracer;
import org.springframework.cloud.sleuth.annotation.NewSpan;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@GrpcService(interceptors = {LogGrpcInterceptor.class})
public class BankAccountGrpcHandler extends ReactorBankAccountServiceGrpc.BankAccountServiceImplBase {

  private final BankAccountService bankAccountService;
  private final Tracer tracer;
  private final Validator validator;
  private static final Long TIMEOUT_MILLIS = 5000L;

  @Override
  @NewSpan
  public Mono<CreateBankAccountResponse> createBankAccount(Mono<CreateBankAccountRequest> request) {
    return request.flatMap(req -> bankAccountService.createBankAccount(validate(BankAccountMapper.of(req)))
            .doOnNext(v -> spanTag("req", req.toString())))
        .map(bankAccount -> CreateBankAccountResponse.newBuilder().setBankAccount(BankAccountMapper.toGrpc(bankAccount)).build())
        .timeout(Duration.ofMillis(TIMEOUT_MILLIS))
        .doOnError(this::spanError)
        .doOnSuccess(result -> log.info("created account: {}", result.getBankAccount()));
  }

  @Override
  @NewSpan
  public Mono<GetBankAccountByIdResponse> getBankAccountById(Mono<GetBankAccountByIdRequest> request) {
    return request.flatMap(req -> bankAccountService.getBankAccountById(UUID.fromString(req.getId()))
            .doOnNext(v -> spanTag("id", req.getId()))
            .doOnSuccess(bankAccount -> spanTag("bankAccount", bankAccount.toString()))
            .map(bankAccount -> GetBankAccountByIdResponse.newBuilder().setBankAccount(BankAccountMapper.toGrpc(bankAccount)).build()))
        .timeout(Duration.ofMillis(TIMEOUT_MILLIS))
        .doOnError(this::spanError)
        .doOnSuccess(response -> log.info("bankAccount: {}", response.getBankAccount()));
  }


  @Override
  @NewSpan
  public Mono<DepositBalanceResponse> depositBalance(Mono<DepositBalanceRequest> request) {
    return request
        .flatMap(req -> bankAccountService.depositAmount(UUID.fromString(req.getId()), BigDecimal.valueOf(req.getBalance()))
            .doOnEach(v -> spanTag("req", req.toString()))
            .map(bankAccount -> DepositBalanceResponse.newBuilder().setBankAccount(BankAccountMapper.toGrpc(bankAccount)).build()))
        .timeout(Duration.ofMillis(TIMEOUT_MILLIS))
        .doOnError(this::spanError)
        .doOnSuccess(response -> log.info("bankAccount: {}", response.getBankAccount()));
  }

  @Override
  @NewSpan
  public Mono<WithdrawBalanceResponse> withdrawBalance(Mono<WithdrawBalanceRequest> request) {
    return request.flatMap(req -> bankAccountService.withdrawAmount(UUID.fromString(req.getId()), BigDecimal.valueOf(req.getBalance()))
            .doOnNext(v -> spanTag("req", req.toString()))
            .map(bankAccount -> WithdrawBalanceResponse.newBuilder().setBankAccount(BankAccountMapper.toGrpc(bankAccount)).build()))
        .timeout(Duration.ofMillis(TIMEOUT_MILLIS))
        .doOnError(this::spanError)
        .doOnSuccess(response -> log.info("bankAccount: {}", response.getBankAccount()));
  }

  @Override
  @NewSpan
  public Flux<GetAllByBalanceResponse> getAllByBalance(Mono<GetAllByBalanceRequest> request) {
    return request
        .flatMapMany(req -> bankAccountService.findBankAccountByBalanceBetween(BankAccountMapper.findByBalanceRequestDtoFromGrpc(req))
            .doOnNext(v -> spanTag("req", req.toString()))
            .map(bankAccount -> GetAllByBalanceResponse.newBuilder().setBankAccount(BankAccountMapper.toGrpc(bankAccount)).build()))
        .timeout(Duration.ofMillis(TIMEOUT_MILLIS))
        .doOnError(this::spanError)
        .doOnNext(response -> log.info("bankAccount: {}", response.getBankAccount()));
  }

  @Override
  @NewSpan
  public Mono<GetAllByBalanceWithPaginationResponse> getAllByBalanceWithPagination(Mono<GetAllByBalanceWithPaginationRequest> request) {
    return request.flatMap(req -> bankAccountService.findAllBankAccountsByBalance(BankAccountMapper.findByBalanceRequestDtoFromGrpc(req))
            .doOnNext(v -> spanTag("req", req.toString()))
            .map(BankAccountMapper::toPaginationGrpcResponse))
        .timeout(Duration.ofMillis(TIMEOUT_MILLIS))
        .doOnError(this::spanError)
        .doOnSuccess(response -> log.info("response: {}", response.toString()));
  }

  private <T> T validate(T data) {
    var errors = validator.validate(data);
    if (!errors.isEmpty()) throw new ConstraintViolationException(errors);
    return data;
  }

  private void spanTag(String key, String value) {
    var span = tracer.currentSpan();
    if (span != null) span.tag(key, value);
  }

  private void spanError(Throwable ex) {
    var span = tracer.currentSpan();
    if (span != null) span.error(ex);
  }

}
