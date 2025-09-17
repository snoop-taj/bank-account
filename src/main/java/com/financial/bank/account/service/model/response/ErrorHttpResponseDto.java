package com.financial.bank.account.service.model.response;

import java.time.LocalDateTime;

public record ErrorHttpResponseDto(
        int Status,
        String message,
        LocalDateTime timestamp) {
}