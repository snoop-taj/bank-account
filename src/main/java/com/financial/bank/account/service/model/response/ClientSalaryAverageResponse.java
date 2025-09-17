package com.financial.bank.account.service.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClientSalaryAverageResponse {
  private Double salaryAverage;
}
