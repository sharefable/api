package com.sharefable.api.transport;

import lombok.Data;

import java.util.List;
import java.util.Optional;

@Data
@GenerateTSDef
public class LlmJobInfo {
  private Object ip;
  private Optional<LlmMetadata> metaClient;
  private List<Object> iexec;
  private Object op;
  private Optional<Object> err;
}
