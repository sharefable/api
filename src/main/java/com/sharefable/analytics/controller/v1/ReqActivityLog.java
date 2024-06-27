package com.sharefable.analytics.controller.v1;

import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReqActivityLog {
  private Timestamp eventTime;

  private Long encEntityId;

  private String event;

  private String aid;

  private String sid;

  private Integer clockOffset;

  private String tz;

  private Object payload;
}
