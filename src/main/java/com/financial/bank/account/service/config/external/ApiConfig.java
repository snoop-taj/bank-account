package com.financial.bank.account.service.config.external;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.financial.bank.account.service.exception.BankAccountApiWebResponseException;
import com.financial.bank.account.service.service.storage.DataNodeHadoopServiceClient;
import com.financial.bank.account.service.service.storage.NameNodeHadoopServiceClient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;
import org.springframework.cloud.sleuth.Tracer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import reactivefeign.client.ReactiveHttpRequestInterceptor;
import reactivefeign.client.ReactiveHttpRequestInterceptors;
import reactivefeign.client.ReactiveHttpResponse;
import reactivefeign.client.statushandler.ReactiveStatusHandler;
import reactivefeign.webclient.WebReactiveFeign;
import reactor.core.publisher.Mono;

import static com.financial.bank.account.service.util.ErrorMessages.INTERNAL_SERVER_ERROR;
import static reactivefeign.utils.HttpUtils.familyOf;

/**
 * Reactive webflux client Configuration.
 */
@Configuration
@AllArgsConstructor
public class ApiConfig {
  private static final String X_CORRELATION_ID = "X-Correlation-Id";

  private static final String X_APPLICATION = "X-Application";

  private static final String APPLICATION_ID = "CLIENT_APP";

  private static final String X_ORIGINATOR = "X-Originator";

  private static final String ORIGINATOR_PTS = "PTS";

  private static final String X_USER = "X-User";
  private ServiceUrls serviceUrls;
  private ObjectMapper mapper;

  @Bean
  public NameNodeHadoopServiceClient nameNodehadoopServiceClient(Tracer tracer) {

    return WebReactiveFeign.<NameNodeHadoopServiceClient>builder()
        .addRequestInterceptor(addCorrelationIdHeader(tracer))
        .addRequestInterceptor(
            ReactiveHttpRequestInterceptors.addHeader(X_APPLICATION, APPLICATION_ID))
        .addRequestInterceptor(
            ReactiveHttpRequestInterceptors.addHeader(X_USER, APPLICATION_ID))
        .statusHandler(customServiceStatusHandler())
        .objectMapper(mapper)
        .target(NameNodeHadoopServiceClient.class, serviceUrls.getNameNodeServiceApi());
  }

  @Bean
  public DataNodeHadoopServiceClient dataNodehadoopServiceClient(Tracer tracer) {

    return WebReactiveFeign.<DataNodeHadoopServiceClient>builder()
        .addRequestInterceptor(addCorrelationIdHeader(tracer))
        .addRequestInterceptor(
            ReactiveHttpRequestInterceptors.addHeader(X_APPLICATION, APPLICATION_ID))
        .addRequestInterceptor(
            ReactiveHttpRequestInterceptors.addHeader(X_USER, APPLICATION_ID))
        .statusHandler(customServiceStatusHandler())
        .objectMapper(mapper)
        .target(DataNodeHadoopServiceClient.class, serviceUrls.getDataNodeServiceApi());
  }

  /**
   * StatusHandler for WebReactiveFeign client.
   */
  public ReactiveStatusHandler customServiceStatusHandler() {
    return new ReactiveStatusHandler() {

      @Override
      public boolean shouldHandle(final int status) {
        return familyOf(status).isError();
      }

      @Override
      @SuppressWarnings("unchecked")
      public Mono<? extends Throwable> decode(final String s, final ReactiveHttpResponse response) {
        final var errorMessage = ((Mono<byte[]>) response.bodyData())
            .map(jsonBody -> new String(jsonBody, StandardCharsets.UTF_8))
            .map(message -> Pair.of(message, extractErrorMessage(message)));

        return switch (response.status()) {
          case 400, 401, 404 -> errorMessage.map(message -> new BankAccountApiWebResponseException(
              HttpStatus.valueOf(response.status()), message.getSecond(), message.getFirst()));
          default -> errorMessage.map(message -> new BankAccountApiWebResponseException(
              HttpStatus.INTERNAL_SERVER_ERROR, message.getSecond(), message.getFirst()));
        };
      }
    };
  }

  private @NonNull String extractErrorMessage(final String jsonBody) {
    try {
      final var message = mapper.readValue(jsonBody, ServiceError.class).getMessage();
      return Objects.nonNull(message) ? message : INTERNAL_SERVER_ERROR;
    } catch (final JsonProcessingException e) {
      return INTERNAL_SERVER_ERROR;
    }
  }

  @Data
  @JsonIgnoreProperties(ignoreUnknown = true)
  private static class ServiceError {
    private String message;
  }

  private ReactiveHttpRequestInterceptor addCorrelationIdHeader(final Tracer tracer) {
    final var baggage = Mono.deferContextual(ctx -> Mono.just(ctx.get(Tracer.class)))
        .mapNotNull(s -> Objects.requireNonNull(s.getBaggage(X_CORRELATION_ID)).get())
        .onErrorReturn(Optional.ofNullable(tracer.currentSpan()).orElse(tracer.nextSpan()).context()
            .traceId());
    return request -> baggage.map(s -> {
      request.headers().put(X_CORRELATION_ID, List.of(Objects.requireNonNull(s)));
      return request;
    });
  }
}
