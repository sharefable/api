package com.sharefable.api.transport;

import lombok.Data;

@Data
@GenerateTSDef
public class LlmJobInfo {
  private Object ip;
  private Object metaClient;
  private Object iexec;
  private Object op;
  private Object err;
}
