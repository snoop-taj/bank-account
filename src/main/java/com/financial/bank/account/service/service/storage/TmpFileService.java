package com.financial.bank.account.service.service.storage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

import lombok.SneakyThrows;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.codec.multipart.Part;
import org.springframework.stereotype.Component;

@Component
public class TmpFileService {
  @SneakyThrows
  public String writeFile(Part filePart) {
    var path = Files.createTempFile(filePart.name(), ".tmp");
    var channel = Files.newByteChannel(path, StandardOpenOption.WRITE);
    DataBufferUtils.write(filePart.content(), channel).subscribe(DataBufferUtils.releaseConsumer());
    return path.toString();

  }

  public boolean deleteFile(String path) throws IOException {
    File file = new File(path);
    return file.delete();
  }
}
