package com.financial.bank.account.service.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Constant File.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ErrorMessages {

    public static final String INTERNAL_SERVER_ERROR = "Internal Server Error";

    public static final String MISSING_CORRELATION_ID = "Missing X-Correlation-ID header.";
    public static final String EMPTY_FILE_CONTENT = "Empty file content";
}
