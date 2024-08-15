package com.sharefable.api.transport;

import com.fasterxml.jackson.annotation.JsonValue;

@GenerateTSDef
public enum JobProcessingStatus {
  Failed(0),
  Touched(1),
  InProcess(2),
  Processed(3),
  // Sometime job requires multiple system to work in synergy. In that case once the job is marked
  // processed or failed, a second system can handle it the success or failure by reading the information
  // and moving the job status is closed. This is not mandatory as not all job requires this
  Closed(4);

  public final Integer value;

  JobProcessingStatus(Integer value) {
    this.value = value;
  }

  @JsonValue
  public int getValue() {
    return value;
  }
}
