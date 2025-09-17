package com.financial.bank.account.service.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpStatus;

/**
 * Document Migration Api Web Response Exception.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BankAccountApiWebResponseException extends RuntimeException {

    private final HttpStatus httpStatus;

    private final String originalMessage;

    /**
     * DocumentMigrationApiWebResponseException.
     */
    public BankAccountApiWebResponseException(final HttpStatus httpStatus, final String message) {
        super(message);
        this.httpStatus = httpStatus;
        this.originalMessage = null;
    }

    /**
     * DocumentMigrationApiWebResponseException.
     */
    public BankAccountApiWebResponseException(final HttpStatus httpStatus, final String message,
                                                    final Throwable t) {
        super(message, t);
        this.httpStatus = httpStatus;
        this.originalMessage = null;
    }

    /**
     * DocumentMigrationApiWebResponseException.
     */
    public BankAccountApiWebResponseException(final HttpStatus httpStatus, final String message,
        final String originalMessage) {
        super(message);
        this.httpStatus = httpStatus;
        this.originalMessage = originalMessage;
    }
}
