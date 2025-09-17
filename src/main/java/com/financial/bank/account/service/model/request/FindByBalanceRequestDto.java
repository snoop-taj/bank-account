package com.financial.bank.account.service.model.request;

import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public record FindByBalanceRequestDto(
        BigDecimal min,
        BigDecimal max,
        Pageable pageable) {
}