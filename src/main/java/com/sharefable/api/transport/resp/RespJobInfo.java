package com.sharefable.api.transport.resp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sharefable.api.transport.GenerateTSDef;
import com.sharefable.api.transport.LlmJobProcessingInfo;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Slf4j
@GenerateTSDef
public class RespJobInfo {
  private Object ip;
  private Object metaClient;
  private Object op;
  private Object err;

  public static RespJobInfo from(LlmJobProcessingInfo jobInfo) {
    return RespJobInfo.builder()
      .ip(jobInfo.getIp())
      .metaClient(jobInfo.getMetaClient())
      .op(jobInfo.getOp())
      .err(jobInfo.getErr())
      .build();
  }
}
