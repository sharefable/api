package com.sharefable.api.transport;

import lombok.Data;

@Data
@GenerateTSDef
public class LlmOpsJobInfo {
  private Object ip;
  private Object metaClient;
  private Object metaJob;
  private Object iexec;
  private Object op;
  private Object err;
}
