package com.financial.bank.account.service.service.storage;

import java.io.File;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import com.financial.bank.account.service.config.AppProperties;
import com.financial.bank.account.service.exception.BankAccountApiWebResponseException;
import com.financial.bank.account.service.util.ErrorMessages;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.codec.multipart.Part;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@Slf4j
@AllArgsConstructor
public class HadoopFileService implements FileStorage {

  private NameNodeHadoopServiceClient nameNodeHadoopServiceClient;
  private DataNodeHadoopServiceClient dataNodeHadoopServiceClient;
  private TmpFileService tmpFileService;
  private AppProperties properties;
  @Override
  public Mono<Void> writeFile(Part filePart) {
//    return filePart.content()
//        .map(dataBuffer -> {
//        byte[] bytes = new byte[dataBuffer.readableByteCount()];
//        dataBuffer.read(bytes);
//        DataBufferUtils.release(dataBuffer);
//
//        return bytes;
//        })
//        .flatMap(x -> nameNodeHadoopServiceClient.createPath(properties.getFilePath().concat(properties.getFileName()))
//            .flatMap(dataNode -> {
//              var query = splitQuery(URI.create(dataNode.getLocation()));
////              var file = new File(tmpFileService.writeFile(filePart));
////              if (file.length() == 0) {
////                return Mono.error(
////                    new DataIngestionApiWebResponseException(HttpStatus.BAD_REQUEST, ErrorMessages.EMPTY_FILE_CONTENT));
////              }
////              var formData = new FormData(MediaType.MULTIPART_FORM_DATA_VALUE, properties.getFileName(), x);
//              return dataNodeHadoopServiceClient.upload(properties.getFilePath().concat(properties.getFileName()), query, x);
//
//            }))
//        .onErrorMap(DataIngestionApiWebResponseException.class, HadoopFileService::mapError)
//        .then();
   return nameNodeHadoopServiceClient.createPath(properties.getFilePath().concat(properties.getFileName()))
       .publishOn(Schedulers.boundedElastic())
       .flatMap(dataNode -> {
         var query = splitQuery(URI.create(dataNode.getLocation()));
//         var file = new File(tmpFileService.writeFile(filePart));
//         if (file.length() == 0) {
//           return Mono.error(
//               new BankAccountApiWebResponseException(HttpStatus.BAD_REQUEST, ErrorMessages.EMPTY_FILE_CONTENT));
//         }
//         filePart.headers().remove("Content-Disposition");
         filePart.headers().remove("Content-Type");
         return dataNodeHadoopServiceClient.upload(properties.getFilePath().concat(properties.getFileName()), query, filePart);
       })
       .onErrorMap(BankAccountApiWebResponseException.class, HadoopFileService::mapError);
  }

  public static Map<String, String> splitQuery(URI url) {
    var queryPairs = new LinkedHashMap<String, String>();
    String query = url.getQuery();
    String[] pairs = query.split("&");
    for (String pair : pairs) {
      int idx = pair.indexOf("=");
      queryPairs.put(URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8), URLDecoder.decode(pair.substring(idx + 1),
          StandardCharsets.UTF_8));
    }
    return queryPairs;
  }

  private static Throwable mapError(final BankAccountApiWebResponseException error) {
    log.error("Cloning beneficiary failed: {} {}", error.getMessage(), error.getOriginalMessage());

    return switch (error.getHttpStatus()) {
      case BAD_REQUEST, NOT_FOUND -> new BankAccountApiWebResponseException(error.getHttpStatus(),
          error.getMessage(), error);
      default -> new BankAccountApiWebResponseException(error.getHttpStatus(),
          ErrorMessages.INTERNAL_SERVER_ERROR, error);
    };
  }
}
