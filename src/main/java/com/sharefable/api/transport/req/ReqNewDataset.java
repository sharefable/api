package com.sharefable.api.transport.req;

import com.sharefable.api.common.Utils;
import com.sharefable.api.transport.GenerateTSDef;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@GenerateTSDef
@Slf4j
public record ReqNewDataset(String name) {
  public ReqNewDataset normalizeDisplayName() {
    return new ReqNewDataset(Utils.normalizeWhitespace(name()));
  }

  public ReqNewDataset isValidDatasetName() {
    ReqNewDataset dataset = normalizeDisplayName();
    if (!(dataset.name().length() <= 60 && dataset.name().matches("^[a-zA-Z0-9_]+$"))) {
      log.error("The Dataset name is not valid {}", dataset.name());
      throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "The Dataset name is not valid");
    }
    return dataset;
  }
}
