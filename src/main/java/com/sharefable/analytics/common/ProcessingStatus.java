package com.sharefable.analytics.common;

import com.sharefable.api.transport.GenerateTSDef;

@GenerateTSDef
public enum ProcessingStatus {
  Touched,
  InProgress,
  Successful,
  Failed
}
