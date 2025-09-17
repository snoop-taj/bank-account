package com.financial.bank.account.service.model.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.financial.bank.account.service.model.Currency;

public record BankAccountSuccessResponseDto(
        String id,
        String email,
        String firstName,
        String lastName,
        String address,
        String phone,
        Currency currency,
        BigDecimal balance,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}