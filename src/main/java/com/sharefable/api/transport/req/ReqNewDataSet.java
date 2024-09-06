package com.sharefable.api.transport.req;

import com.sharefable.api.common.Utils;
import com.sharefable.api.transport.GenerateTSDef;

@GenerateTSDef
public record ReqNewDataSet(String name) {
  public ReqNewDataSet normalizeDisplayName() {
    return new ReqNewDataSet(Utils.normalizeWhitespace(name()));
  }
}
