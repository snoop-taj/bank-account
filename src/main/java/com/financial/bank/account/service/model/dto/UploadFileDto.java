package com.financial.bank.account.service.model.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.http.codec.multipart.Part;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UploadFileDto {
  @NonNull
  private List<Part> file;
}
