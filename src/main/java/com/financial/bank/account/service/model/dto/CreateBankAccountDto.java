package com.financial.bank.account.service.model.dto;


import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Email;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

import com.financial.bank.account.service.model.Currency;

public record CreateBankAccountDto(@Email String email,
                                   @Size(min = 3, max = 60) String firstName,
                                   @Size(min = 3, max = 60) String lastName,
                                   @Size(min = 3, max = 560) String address,
                                   @Size(min = 3, max = 60) String phone,
                                   Currency currency,
                                   @DecimalMin(value = "0.0") BigDecimal balance) {
}