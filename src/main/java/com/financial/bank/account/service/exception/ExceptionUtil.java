package com.financial.bank.account.service.exception;

import static com.financial.bank.account.service.util.ErrorMessages.INTERNAL_SERVER_ERROR;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Exception Handling.
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ExceptionUtil {

    /**
     * Returns ResponseStatusException with custom msg and http status code.
     */
    public static ResponseStatusException responseException(final @NonNull Throwable e) {
        log.error("Error occurred in Bank Account API", e);
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        String msg = INTERNAL_SERVER_ERROR;
        if (e instanceof BankAccountApiWebResponseException) {
            httpStatus = ((BankAccountApiWebResponseException) e).getHttpStatus();
            msg = e.getMessage();
        }
        log.error("ResponseStatusException httpStatus {} msg {}", httpStatus, msg);
        return new ResponseStatusException(httpStatus, msg);
    }
}
