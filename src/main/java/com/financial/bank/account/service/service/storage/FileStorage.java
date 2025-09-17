package com.financial.bank.account.service.service.storage;

import org.springframework.http.codec.multipart.Part;
import reactor.core.publisher.Mono;

public interface FileStorage {

  Mono<Void> writeFile(Part path);

}
