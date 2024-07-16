package com.sharefable.analytics.transport;

import com.sharefable.analytics.common.ProcessingStatus;
import com.sharefable.api.transport.OptionalPropInTS;
import lombok.Data;

import java.sql.Timestamp;

@Data
public class ReqUpdateAnalyticsJob {
  @OptionalPropInTS
  private ProcessingStatus jobStatus;

  @OptionalPropInTS
  private Timestamp lowWatermark;

  @OptionalPropInTS
  private Timestamp highWatermark;

  @OptionalPropInTS
  private Object jobData;
}
