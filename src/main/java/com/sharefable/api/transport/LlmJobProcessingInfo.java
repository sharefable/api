package com.sharefable.api.transport;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LlmJobProcessingInfo extends JobProcessingInfo {
  public static final String DISCRIMINATOR = "LLM_OPS";
  private Object ip;
  private Object metaClient;
  private Object metaJob;
  private Object iexec;
  private Object op;
  private Object err;

  @Override
  @JsonIgnore
  public String getType() {
    return DISCRIMINATOR;
  }
}
